const APP_NAME = "Aegis Consolidated Industries";
const PLATFORM_TAGLINE = "Aegis Consolidated Industries — Healthcare, Consumer Essentials, Agribusiness & Retail.";
const SESSION_HOURS = 12;

function json(data, status = 200) {
    return Response.json(data, { status });
}

function apiError(status, errorCode, message, path, fieldErrors = {}) {
    return json(
        {
            timestamp: new Date().toISOString(),
            status,
            errorCode,
            message,
            path,
            fieldErrors
        },
        status
    );
}

function base64ToBytes(b64) {
    const binary = atob(b64);
    const bytes = new Uint8Array(binary.length);
    for (let i = 0; i < binary.length; i++) {
        bytes[i] = binary.charCodeAt(i);
    }
    return bytes;
}

function bytesToBase64(bytes) {
    let binary = "";
    for (let i = 0; i < bytes.length; i++) {
        binary += String.fromCharCode(bytes[i]);
    }
    return btoa(binary);
}

async function hashPassword(rawPassword) {
    const salt = new Uint8Array(16);
    crypto.getRandomValues(salt);
    const keyMaterial = await crypto.subtle.importKey(
        "raw",
        new TextEncoder().encode(rawPassword),
        "PBKDF2",
        false,
        ["deriveBits"]
    );
    const bits = await crypto.subtle.deriveBits(
        { name: "PBKDF2", hash: "SHA-256", salt, iterations: 10000 },
        keyMaterial,
        256
    );
    return `${bytesToBase64(salt)}:${bytesToBase64(new Uint8Array(bits))}`;
}

async function verifyPassword(rawPassword, storedHash) {
    if (!rawPassword || !storedHash || !storedHash.includes(":")) {
        return false;
    }
    const [saltB64, expectedB64] = storedHash.split(":", 2);
    const salt = base64ToBytes(saltB64);
    const expected = base64ToBytes(expectedB64);
    const keyMaterial = await crypto.subtle.importKey(
        "raw",
        new TextEncoder().encode(rawPassword),
        "PBKDF2",
        false,
        ["deriveBits"]
    );
    const actualBits = await crypto.subtle.deriveBits(
        { name: "PBKDF2", hash: "SHA-256", salt, iterations: 10000 },
        keyMaterial,
        256
    );
    const [hExpected, hActual] = await Promise.all([
        crypto.subtle.digest("SHA-256", expected),
        crypto.subtle.digest("SHA-256", actualBits)
    ]);
    return crypto.subtle.timingSafeEqual(hExpected, hActual);
}

function computeDisplayBadge(user) {
    const base = `${user.full_name} [${user.role}]`;
    if (user.role === "ADMIN") {
        return `${base} - ${user.admin_level || "SYSTEM_ADMIN"}`;
    }
    if (user.role === "EDITOR") {
        return `${base} (Beat: ${user.assigned_beat || "Corporate News & Events"})`;
    }
    return `${base} @ ${user.organization_name || "Independent Partner"}`;
}

function computeAccessSummary(user) {
    if (user.role === "ADMIN") {
        return `Full administrative control (divisions, brands, products, news, events, inquiries) [${user.admin_level || "SYSTEM_ADMIN"}]`;
    }
    if (user.role === "EDITOR") {
        return `Editorial publishing and catalog management for beat: ${user.assigned_beat || "Corporate News & Events"}`;
    }
    return `Public catalog browsing and business inquiry submission for: ${user.organization_name || "Independent Partner"}`;
}

function toLoginResponse(user, token) {
    return {
        token,
        userId: user.id,
        fullName: user.full_name,
        email: user.email,
        role: user.role,
        displayBadge: computeDisplayBadge(user),
        accessSummary: computeAccessSummary(user),
        platformOrigin: APP_NAME
    };
}

function extractToken(request) {
    const authHeader = request.headers.get("Authorization");
    if (authHeader && authHeader.startsWith("Bearer ")) {
        const bearer = authHeader.slice(7).trim();
        if (bearer) {
            return bearer;
        }
    }
    const alt = request.headers.get("X-Auth-Token");
    return alt && alt.trim() ? alt.trim() : null;
}

async function requireAuth(request, env, path, allowedRoles = null) {
    const token = extractToken(request);
    if (!token) {
        return { error: apiError(401, "UNAUTHORIZED", "Authentication required. Provide a valid Bearer token.", path) };
    }
    const row = await env.DB.prepare(
        `SELECT s.token, s.expires_at, u.* FROM sessions s JOIN users u ON u.id = s.user_id WHERE s.token = ?`
    )
        .bind(token)
        .first();
    if (!row) {
        return { error: apiError(401, "UNAUTHORIZED", "Authentication required. Invalid or expired token.", path) };
    }
    if (new Date(row.expires_at).getTime() <= Date.now()) {
        await env.DB.prepare("DELETE FROM sessions WHERE token = ?").bind(token).run();
        return { error: apiError(401, "UNAUTHORIZED", "Session expired. Please sign in again.", path) };
    }
    if (allowedRoles && !allowedRoles.includes(row.role)) {
        return { error: apiError(403, "FORBIDDEN", `Role ${row.role} is not permitted to access this resource.`, path) };
    }
    return { user: row, token };
}

async function readJsonBody(request, path) {
    try {
        return { body: await request.json() };
    } catch {
        return { error: apiError(400, "BAD_REQUEST", "Invalid JSON request body.", path) };
    }
}

function mapProduct(row) {
    return {
        id: row.id,
        sku: row.sku,
        name: row.name,
        price: Number(row.price),
        stockQuantity: row.stock_quantity,
        unit: row.unit,
        description: row.description,
        active: Boolean(row.active),
        brandId: row.brand_id,
        brandName: row.brand_name || null
    };
}

function mapNews(row) {
    const state = row.published ? "PUBLISHED" : "DRAFT";
    return {
        id: row.id,
        title: row.title,
        category: row.category,
        content: row.content,
        authorName: row.author_name,
        published: Boolean(row.published),
        publishedAt: row.published_at,
        createdAt: row.created_at,
        formattedLine: `[NEWS][${row.category}][${state}] ${row.title} — by ${row.author_name}`
    };
}

function mapEvent(row) {
    const state = row.published ? "PUBLISHED" : "DRAFT";
    return {
        id: row.id,
        title: row.title,
        location: row.location,
        description: row.description,
        eventDate: row.event_date,
        published: Boolean(row.published),
        publishedAt: row.published_at,
        formattedLine: `[EVENT][${row.event_date}][${state}] ${row.title} @ ${row.location}`
    };
}

function mapInquiry(row) {
    return {
        id: row.id,
        senderName: row.sender_name,
        senderEmail: row.sender_email,
        organization: row.organization,
        subject: row.subject,
        message: row.message,
        status: row.status,
        createdAt: row.created_at
    };
}

async function recordBroadcast(env, title) {
    const now = new Date().toISOString();
    const entry = `${now} [edge-broadcast] NEWS_PUBLISHED: ${title}`;
    await env.DB.batch([
        env.DB.prepare("INSERT INTO audit_log (entry, created_at) VALUES (?, ?)").bind(entry, now),
        env.DB.prepare(
            `INSERT INTO app_meta (key, value) VALUES ('total_broadcasts_sent', '1')
             ON CONFLICT(key) DO UPDATE SET value = CAST(CAST(value AS INTEGER) + 1 AS TEXT)`
        )
    ]);
}

async function listDivisionsWithBrands(env) {
    const [divs, brands] = await Promise.all([
        env.DB.prepare("SELECT * FROM business_divisions ORDER BY id").all(),
        env.DB.prepare(
            `SELECT b.*, COUNT(p.id) AS product_count
             FROM brands b LEFT JOIN products p ON p.brand_id = b.id
             GROUP BY b.id ORDER BY b.id`
        ).all()
    ]);
    return (divs.results || []).map((d) => ({
        id: d.id,
        code: d.code,
        name: d.name,
        sectorSummary: d.sector_summary,
        headName: d.head_name,
        brands: (brands.results || [])
            .filter((b) => b.division_id === d.id)
            .map((b) => ({
                id: b.id,
                name: b.name,
                tagline: b.tagline,
                originCountry: b.origin_country,
                productCount: Number(b.product_count || 0)
            }))
    }));
}

async function listBrandsWithProducts(env, divisionId = null) {
    const brandStmt = divisionId
        ? env.DB.prepare(
              `SELECT b.*, d.name AS division_name FROM brands b
               LEFT JOIN business_divisions d ON d.id = b.division_id
               WHERE b.division_id = ? ORDER BY b.id`
          ).bind(divisionId)
        : env.DB.prepare(
              `SELECT b.*, d.name AS division_name FROM brands b
               LEFT JOIN business_divisions d ON d.id = b.division_id ORDER BY b.id`
          );
    const [brands, products] = await Promise.all([
        brandStmt.all(),
        env.DB.prepare(
            `SELECT p.*, b.name AS brand_name FROM products p
             LEFT JOIN brands b ON b.id = p.brand_id ORDER BY p.id`
        ).all()
    ]);
    return (brands.results || []).map((b) => ({
        id: b.id,
        name: b.name,
        tagline: b.tagline,
        originCountry: b.origin_country,
        divisionId: b.division_id,
        divisionName: b.division_name || null,
        products: (products.results || []).filter((p) => p.brand_id === b.id).map(mapProduct)
    }));
}

function validateInquiry(body) {
    const errors = {};
    const senderName = String(body?.senderName || "").trim();
    const senderEmail = String(body?.senderEmail || "").trim();
    const subject = String(body?.subject || "").trim();
    const message = String(body?.message || "").trim();

    if (senderName.length < 2 || senderName.length > 120) {
        errors.senderName = "size must be between 2 and 120";
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(senderEmail)) {
        errors.senderEmail = "must be a well-formed email address";
    }
    if (subject.length < 3 || subject.length > 160) {
        errors.subject = "size must be between 3 and 160";
    }
    if (message.length < 5 || message.length > 1500) {
        errors.message = "size must be between 5 and 1500";
    }
    return {
        errors,
        cleaned: {
            senderName,
            senderEmail: senderEmail.toLowerCase(),
            organization: String(body?.organization || "").trim(),
            subject,
            message
        }
    };
}

async function handleApi(request, env, url) {
    const path = url.pathname;
    const method = request.method.toUpperCase();

    if (method === "GET" && path === "/api/health") {
        const [broadcastRow, auditRow, usersRow] = await Promise.all([
            env.DB.prepare("SELECT value FROM app_meta WHERE key = 'total_broadcasts_sent'").first(),
            env.DB.prepare("SELECT COUNT(*) AS cnt FROM audit_log").first(),
            env.DB.prepare("SELECT COUNT(*) AS cnt FROM users").first()
        ]);
        return json({
            status: "UP",
            application: APP_NAME,
            disclaimer: PLATFORM_TAGLINE,
            socketServerRunning: false,
            socketPort: 9090,
            connectedClients: 0,
            totalBroadcastsSent: Number(broadcastRow?.value || 0),
            asyncAuditTasksCompleted: Number(auditRow?.cnt || 0),
            createdUsersCount: Number(usersRow?.cnt || 0)
        });
    }

    // Auth routes
    if (method === "POST" && path === "/api/auth/login") {
        const parsed = await readJsonBody(request, path);
        if (parsed.error) return parsed.error;
        const email = String(parsed.body?.email || "").trim().toLowerCase();
        const password = String(parsed.body?.password || "");
        if (!email || !password) {
            return apiError(400, "VALIDATION_FAILED", "Email and password are required.", path);
        }
        const user = await env.DB.prepare("SELECT * FROM users WHERE LOWER(email) = ?").bind(email).first();
        if (!user || !(await verifyPassword(password, user.password_hash))) {
            return apiError(401, "UNAUTHORIZED", "Invalid email or password.", path);
        }
        const token = crypto.randomUUID();
        const expiresAt = new Date(Date.now() + SESSION_HOURS * 3600 * 1000).toISOString();
        await env.DB.prepare("INSERT INTO sessions (token, user_id, expires_at) VALUES (?, ?, ?)")
            .bind(token, user.id, expiresAt)
            .run();
        return json(toLoginResponse(user, token));
    }

    if (method === "POST" && path === "/api/auth/register") {
        const parsed = await readJsonBody(request, path);
        if (parsed.error) return parsed.error;
        const fullName = String(parsed.body?.fullName || "").trim();
        const email = String(parsed.body?.email || "").trim().toLowerCase();
        const password = String(parsed.body?.password || "");
        const org = String(parsed.body?.organizationName || "").trim() || "Independent Partner";
        if (fullName.length < 2 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) || password.length < 6) {
            return apiError(400, "VALIDATION_FAILED", "Valid fullName, email, and password (>=6 chars) required.", path);
        }
        const exists = await env.DB.prepare("SELECT id FROM users WHERE LOWER(email) = ?").bind(email).first();
        if (exists) {
            return apiError(400, "INVALID_DOMAIN_DATA", "An account with this email already exists.", path);
        }
        const hash = await hashPassword(password);
        const res = await env.DB.prepare(
            `INSERT INTO users (user_type, full_name, email, password_hash, role, organization_name)
             VALUES ('CUSTOMER', ?, ?, ?, 'CUSTOMER', ?)`
        )
            .bind(fullName, email, hash, org)
            .run();
        const created = await env.DB.prepare("SELECT * FROM users WHERE id = ?").bind(res.meta.last_row_id).first();
        return json(toLoginResponse(created, null), 201);
    }

    if (method === "POST" && path === "/api/auth/logout") {
        const token = extractToken(request);
        if (token) {
            await env.DB.prepare("DELETE FROM sessions WHERE token = ?").bind(token).run();
        }
        return new Response(null, { status: 204 });
    }

    if (method === "GET" && path === "/api/auth/me") {
        const auth = await requireAuth(request, env, path);
        if (auth.error) return auth.error;
        return json(toLoginResponse(auth.user, auth.token));
    }

    // Public portal endpoints
    if (method === "GET" && path === "/api/divisions") {
        return json(await listDivisionsWithBrands(env));
    }

    let match = path.match(/^\/api\/divisions\/(\d+)$/);
    if (method === "GET" && match) {
        const id = Number(match[1]);
        const all = await listDivisionsWithBrands(env);
        const found = all.find((d) => d.id === id);
        return found ? json(found) : apiError(404, "NOT_FOUND", `BusinessDivision not found with id: ${id}`, path);
    }

    if (method === "GET" && path === "/api/brands") {
        const divParam = url.searchParams.get("divisionId");
        const divisionId = divParam ? Number(divParam) : null;
        return json(await listBrandsWithProducts(env, divisionId));
    }

    match = path.match(/^\/api\/brands\/(\d+)$/);
    if (method === "GET" && match) {
        const id = Number(match[1]);
        const all = await listBrandsWithProducts(env);
        const found = all.find((b) => b.id === id);
        return found ? json(found) : apiError(404, "NOT_FOUND", `Brand not found with id: ${id}`, path);
    }

    if (method === "GET" && path === "/api/products") {
        const brandParam = url.searchParams.get("brandId");
        const search = (url.searchParams.get("search") || "").trim().toLowerCase();
        const rows = brandParam
            ? await env.DB.prepare(
                  `SELECT p.*, b.name AS brand_name FROM products p
                   LEFT JOIN brands b ON b.id = p.brand_id WHERE p.brand_id = ? ORDER BY p.id`
              )
                  .bind(Number(brandParam))
                  .all()
            : await env.DB.prepare(
                  `SELECT p.*, b.name AS brand_name FROM products p
                   LEFT JOIN brands b ON b.id = p.brand_id ORDER BY p.id`
              ).all();
        const mapped = (rows.results || [])
            .map(mapProduct)
            .filter(
                (p) =>
                    !search ||
                    p.name.toLowerCase().includes(search) ||
                    p.description.toLowerCase().includes(search) ||
                    p.sku.toLowerCase().includes(search)
            );
        return json(mapped);
    }

    match = path.match(/^\/api\/products\/(\d+)$/);
    if (method === "GET" && match) {
        const id = Number(match[1]);
        const row = await env.DB.prepare(
            `SELECT p.*, b.name AS brand_name FROM products p
             LEFT JOIN brands b ON b.id = p.brand_id WHERE p.id = ?`
        )
            .bind(id)
            .first();
        return row ? json(mapProduct(row)) : apiError(404, "NOT_FOUND", `Product not found with id: ${id}`, path);
    }

    if (method === "GET" && path === "/api/news") {
        const rows = await env.DB.prepare(
            "SELECT * FROM news_items WHERE published = 1 ORDER BY published_at DESC, id DESC"
        ).all();
        return json((rows.results || []).map(mapNews));
    }

    if (method === "GET" && path === "/api/news/search") {
        const keyword = (url.searchParams.get("keyword") || "").trim().toLowerCase();
        const category = (url.searchParams.get("category") || "").trim().toLowerCase();
        const rows = await env.DB.prepare(
            "SELECT * FROM news_items WHERE published = 1 ORDER BY published_at DESC, id DESC"
        ).all();
        const filtered = (rows.results || [])
            .filter((n) => {
                const catOk = !category || n.category.toLowerCase() === category;
                const kwOk =
                    !keyword ||
                    n.title.toLowerCase().includes(keyword) ||
                    n.content.toLowerCase().includes(keyword);
                return catOk && kwOk;
            })
            .map(mapNews);
        return json(filtered);
    }

    match = path.match(/^\/api\/news\/(\d+)$/);
    if (method === "GET" && match) {
        const id = Number(match[1]);
        const row = await env.DB.prepare("SELECT * FROM news_items WHERE id = ? AND published = 1").bind(id).first();
        return row
            ? json(mapNews(row))
            : apiError(404, "NOT_FOUND", `Published news not found with id: ${id}`, path);
    }

    if (method === "GET" && path === "/api/events") {
        const rows = await env.DB.prepare(
            "SELECT * FROM events WHERE published = 1 ORDER BY event_date ASC, id ASC"
        ).all();
        return json((rows.results || []).map(mapEvent));
    }

    match = path.match(/^\/api\/events\/(\d+)$/);
    if (method === "GET" && match) {
        const id = Number(match[1]);
        const row = await env.DB.prepare("SELECT * FROM events WHERE id = ? AND published = 1").bind(id).first();
        return row
            ? json(mapEvent(row))
            : apiError(404, "NOT_FOUND", `Published event not found with id: ${id}`, path);
    }

    if (method === "GET" && path === "/api/publications") {
        const [newsRows, eventRows] = await Promise.all([
            env.DB.prepare("SELECT * FROM news_items WHERE published = 1 ORDER BY published_at DESC").all(),
            env.DB.prepare("SELECT * FROM events WHERE published = 1 ORDER BY event_date ASC").all()
        ]);
        const pubs = [
            ...(newsRows.results || []).map((n) => ({
                id: n.id,
                publicationType: "NEWS",
                headline: n.title,
                summary: n.content.length <= 140 ? n.content : `${n.content.slice(0, 137)}...`,
                published: true,
                formattedLine: mapNews(n).formattedLine
            })),
            ...(eventRows.results || []).map((e) => ({
                id: e.id,
                publicationType: "EVENT",
                headline: e.title,
                summary: `${e.event_date} @ ${e.location} — ${e.description}`,
                published: true,
                formattedLine: mapEvent(e).formattedLine
            }))
        ];
        return json(pubs);
    }

    if (method === "GET" && path === "/api/departments") {
        const [depts, emps] = await Promise.all([
            env.DB.prepare("SELECT * FROM departments ORDER BY id").all(),
            env.DB.prepare("SELECT * FROM employees ORDER BY id").all()
        ]);
        const mapped = (depts.results || []).map((d) => ({
            id: d.id,
            code: d.code,
            name: d.name,
            location: d.location,
            employees: (emps.results || [])
                .filter((e) => e.department_id === d.id)
                .map((e) => ({
                    id: e.id,
                    employeeCode: e.employee_code,
                    fullName: e.full_name,
                    jobTitle: e.job_title,
                    email: e.email
                }))
        }));
        return json(mapped);
    }

    if (method === "POST" && path === "/api/inquiries") {
        const parsed = await readJsonBody(request, path);
        if (parsed.error) return parsed.error;
        const { errors, cleaned } = validateInquiry(parsed.body);
        if (Object.keys(errors).length > 0) {
            return apiError(400, "VALIDATION_FAILED", "Request validation failed", path, errors);
        }
        const now = new Date().toISOString();
        const res = await env.DB.prepare(
            `INSERT INTO inquiries (sender_name, sender_email, organization, subject, message, status, created_at)
             VALUES (?, ?, ?, ?, ?, 'NEW', ?)`
        )
            .bind(cleaned.senderName, cleaned.senderEmail, cleaned.organization, cleaned.subject, cleaned.message, now)
            .run();
        const created = await env.DB.prepare("SELECT * FROM inquiries WHERE id = ?")
            .bind(res.meta.last_row_id)
            .first();
        return json(mapInquiry(created), 201);
    }

    // Protected Admin / Editor routes
    if (path.startsWith("/api/admin/")) {
        const staffAuth = await requireAuth(request, env, path, ["ADMIN", "EDITOR"]);
        if (staffAuth.error) return staffAuth.error;
        const caller = staffAuth.user;

        // Divisions
        if (path === "/api/admin/divisions" && method === "GET") {
            return json(await listDivisionsWithBrands(env));
        }
        if (path === "/api/admin/divisions" && method === "POST") {
            const parsed = await readJsonBody(request, path);
            if (parsed.error) return parsed.error;
            const d = parsed.body || {};
            const code = String(d.code || "").trim().toUpperCase();
            const name = String(d.name || "").trim();
            const summary = String(d.sectorSummary || "").trim();
            const head = String(d.headName || "").trim();
            if (code.length < 2 || name.length < 2 || summary.length < 5 || head.length < 2) {
                return apiError(400, "VALIDATION_FAILED", "Valid code, name, sectorSummary, and headName required.", path);
            }
            const dup = await env.DB.prepare("SELECT id FROM business_divisions WHERE LOWER(code) = ?").bind(code.toLowerCase()).first();
            if (dup) {
                return apiError(400, "INVALID_DOMAIN_DATA", `Division code already exists: ${code}`, path);
            }
            const res = await env.DB.prepare(
                "INSERT INTO business_divisions (code, name, sector_summary, head_name) VALUES (?, ?, ?, ?)"
            )
                .bind(code, name, summary, head)
                .run();
            const all = await listDivisionsWithBrands(env);
            return json(all.find((x) => x.id === res.meta.last_row_id), 201);
        }
        match = path.match(/^\/api\/admin\/divisions\/(\d+)$/);
        if (match) {
            const id = Number(match[1]);
            if (method === "GET") {
                const all = await listDivisionsWithBrands(env);
                const found = all.find((x) => x.id === id);
                return found ? json(found) : apiError(404, "NOT_FOUND", `BusinessDivision not found with id: ${id}`, path);
            }
            if (method === "PUT") {
                const parsed = await readJsonBody(request, path);
                if (parsed.error) return parsed.error;
                const d = parsed.body || {};
                await env.DB.prepare(
                    "UPDATE business_divisions SET code = ?, name = ?, sector_summary = ?, head_name = ? WHERE id = ?"
                )
                    .bind(String(d.code || "").trim().toUpperCase(), String(d.name || "").trim(), String(d.sectorSummary || "").trim(), String(d.headName || "").trim(), id)
                    .run();
                const all = await listDivisionsWithBrands(env);
                const found = all.find((x) => x.id === id);
                return found ? json(found) : apiError(404, "NOT_FOUND", `BusinessDivision not found with id: ${id}`, path);
            }
            if (method === "DELETE") {
                if (caller.role !== "ADMIN") {
                    return apiError(403, "FORBIDDEN", `Role ${caller.role} is not permitted to access this resource.`, path);
                }
                const res = await env.DB.prepare("DELETE FROM business_divisions WHERE id = ?").bind(id).run();
                return res.meta.changes ? new Response(null, { status: 204 }) : apiError(404, "NOT_FOUND", `BusinessDivision not found with id: ${id}`, path);
            }
        }

        // Brands
        if (path === "/api/admin/brands" && method === "GET") {
            const divId = url.searchParams.get("divisionId");
            return json(await listBrandsWithProducts(env, divId ? Number(divId) : null));
        }
        if (path === "/api/admin/brands" && method === "POST") {
            const parsed = await readJsonBody(request, path);
            if (parsed.error) return parsed.error;
            const b = parsed.body || {};
            const name = String(b.name || "").trim();
            const tagline = String(b.tagline || "").trim();
            const origin = String(b.originCountry || "").trim() || "Bangladesh";
            const divisionId = Number(b.divisionId);
            if (name.length < 2 || tagline.length < 2 || !divisionId) {
                return apiError(400, "VALIDATION_FAILED", "Valid brand name, tagline, and divisionId required.", path);
            }
            const dup = await env.DB.prepare("SELECT id FROM brands WHERE LOWER(name) = ?").bind(name.toLowerCase()).first();
            if (dup) {
                return apiError(400, "INVALID_DOMAIN_DATA", `Brand name already exists: ${name}`, path);
            }
            const res = await env.DB.prepare(
                "INSERT INTO brands (name, tagline, origin_country, division_id) VALUES (?, ?, ?, ?)"
            )
                .bind(name, tagline, origin, divisionId)
                .run();
            const list = await listBrandsWithProducts(env);
            return json(list.find((item) => item.id === res.meta.last_row_id), 201);
        }
        match = path.match(/^\/api\/admin\/brands\/(\d+)$/);
        if (match) {
            const id = Number(match[1]);
            if (method === "PUT") {
                const parsed = await readJsonBody(request, path);
                if (parsed.error) return parsed.error;
                const b = parsed.body || {};
                const name = String(b.name || "").trim();
                const tagline = String(b.tagline || "").trim();
                const origin = String(b.originCountry || "").trim() || "Bangladesh";
                const divisionId = Number(b.divisionId);
                await env.DB.prepare(
                    "UPDATE brands SET name = ?, tagline = ?, origin_country = ?, division_id = ? WHERE id = ?"
                )
                    .bind(name, tagline, origin, divisionId, id)
                    .run();
                const list = await listBrandsWithProducts(env);
                const updated = list.find((item) => item.id === id);
                return updated ? json(updated) : apiError(404, "NOT_FOUND", `Brand not found with id: ${id}`, path);
            }
            if (method === "DELETE") {
                if (caller.role !== "ADMIN") {
                    return apiError(403, "FORBIDDEN", `Role ${caller.role} is not permitted to access this resource.`, path);
                }
                const res = await env.DB.prepare("DELETE FROM brands WHERE id = ?").bind(id).run();
                return res.meta.changes ? new Response(null, { status: 204 }) : apiError(404, "NOT_FOUND", `Brand not found with id: ${id}`, path);
            }
        }

        // Products
        if (path === "/api/admin/products" && method === "GET") {
            const rows = await env.DB.prepare(
                `SELECT p.*, b.name AS brand_name FROM products p
                 LEFT JOIN brands b ON b.id = p.brand_id ORDER BY p.id`
            ).all();
            return json((rows.results || []).map(mapProduct));
        }
        if (path === "/api/admin/products" && method === "POST") {
            const parsed = await readJsonBody(request, path);
            if (parsed.error) return parsed.error;
            const p = parsed.body || {};
            const sku = String(p.sku || "").trim().toUpperCase();
            const name = String(p.name || "").trim();
            const price = Number(p.price);
            const stock = Number(p.stockQuantity);
            const unit = String(p.unit || "").trim();
            const description = String(p.description || "").trim();
            const brandId = Number(p.brandId);
            const active = p.active === undefined ? 1 : p.active ? 1 : 0;
            if (sku.length < 3 || name.length < 2 || Number.isNaN(price) || price < 0 || Number.isNaN(stock) || stock < 0 || !unit || !description || !brandId) {
                return apiError(400, "VALIDATION_FAILED", "Valid SKU, name, price >= 0, stock >= 0, unit, description, and brandId required.", path);
            }
            const dup = await env.DB.prepare("SELECT id FROM products WHERE LOWER(sku) = ?").bind(sku.toLowerCase()).first();
            if (dup) {
                return apiError(400, "INVALID_DOMAIN_DATA", `Product SKU already exists: ${sku}`, path);
            }
            const res = await env.DB.prepare(
                `INSERT INTO products (sku, name, price, stock_quantity, unit, description, active, brand_id)
                 VALUES (?, ?, ?, ?, ?, ?, ?, ?)`
            )
                .bind(sku, name, price, stock, unit, description, active, brandId)
                .run();
            const row = await env.DB.prepare(
                `SELECT p.*, b.name AS brand_name FROM products p LEFT JOIN brands b ON b.id = p.brand_id WHERE p.id = ?`
            )
                .bind(res.meta.last_row_id)
                .first();
            return json(mapProduct(row), 201);
        }
        match = path.match(/^\/api\/admin\/products\/(\d+)$/);
        if (match) {
            const id = Number(match[1]);
            if (method === "PUT") {
                const parsed = await readJsonBody(request, path);
                if (parsed.error) return parsed.error;
                const p = parsed.body || {};
                const sku = String(p.sku || "").trim().toUpperCase();
                const name = String(p.name || "").trim();
                const price = Number(p.price);
                const stock = Number(p.stockQuantity);
                const unit = String(p.unit || "").trim();
                const description = String(p.description || "").trim();
                const brandId = Number(p.brandId);
                const active = p.active === undefined ? 1 : p.active ? 1 : 0;
                await env.DB.prepare(
                    `UPDATE products SET sku = ?, name = ?, price = ?, stock_quantity = ?, unit = ?, description = ?, active = ?, brand_id = ? WHERE id = ?`
                )
                    .bind(sku, name, price, stock, unit, description, active, brandId, id)
                    .run();
                const row = await env.DB.prepare(
                    `SELECT p.*, b.name AS brand_name FROM products p LEFT JOIN brands b ON b.id = p.brand_id WHERE p.id = ?`
                )
                    .bind(id)
                    .first();
                return row ? json(mapProduct(row)) : apiError(404, "NOT_FOUND", `Product not found with id: ${id}`, path);
            }
            if (method === "DELETE") {
                if (caller.role !== "ADMIN") {
                    return apiError(403, "FORBIDDEN", `Role ${caller.role} is not permitted to access this resource.`, path);
                }
                const res = await env.DB.prepare("DELETE FROM products WHERE id = ?").bind(id).run();
                return res.meta.changes ? new Response(null, { status: 204 }) : apiError(404, "NOT_FOUND", `Product not found with id: ${id}`, path);
            }
        }

        // News
        if (path === "/api/admin/news" && method === "GET") {
            const rows = await env.DB.prepare("SELECT * FROM news_items ORDER BY created_at DESC, id DESC").all();
            return json((rows.results || []).map(mapNews));
        }
        if (path === "/api/admin/news" && method === "POST") {
            const parsed = await readJsonBody(request, path);
            if (parsed.error) return parsed.error;
            const n = parsed.body || {};
            const title = String(n.title || "").trim();
            const category = String(n.category || "").trim();
            const content = String(n.content || "").trim();
            const pubNow = Boolean(n.publishImmediately);
            if (title.length < 3 || category.length < 2 || content.length < 10) {
                return apiError(400, "VALIDATION_FAILED", "News title (>=3), category (>=2), and content (>=10) required.", path);
            }
            const now = new Date().toISOString();
            const res = await env.DB.prepare(
                `INSERT INTO news_items (title, category, content, author_name, published, published_at, created_at)
                 VALUES (?, ?, ?, ?, ?, ?, ?)`
            )
                .bind(title, category, content, caller.full_name, pubNow ? 1 : 0, pubNow ? now : null, now)
                .run();
            if (pubNow) {
                await recordBroadcast(env, title);
            }
            const row = await env.DB.prepare("SELECT * FROM news_items WHERE id = ?").bind(res.meta.last_row_id).first();
            return json(mapNews(row), 201);
        }
        match = path.match(/^\/api\/admin\/news\/(\d+)\/publish$/);
        if (match && method === "POST") {
            const id = Number(match[1]);
            const existing = await env.DB.prepare("SELECT * FROM news_items WHERE id = ?").bind(id).first();
            if (!existing) {
                return apiError(404, "NOT_FOUND", `News not found with id: ${id}`, path);
            }
            const pubAt = existing.published_at || new Date().toISOString();
            await env.DB.prepare("UPDATE news_items SET published = 1, published_at = ? WHERE id = ?").bind(pubAt, id).run();
            await recordBroadcast(env, existing.title);
            const updated = await env.DB.prepare("SELECT * FROM news_items WHERE id = ?").bind(id).first();
            return json(mapNews(updated));
        }
        match = path.match(/^\/api\/admin\/news\/(\d+)$/);
        if (match) {
            const id = Number(match[1]);
            if (method === "PUT") {
                const parsed = await readJsonBody(request, path);
                if (parsed.error) return parsed.error;
                const existing = await env.DB.prepare("SELECT * FROM news_items WHERE id = ?").bind(id).first();
                if (!existing) {
                    return apiError(404, "NOT_FOUND", `News not found with id: ${id}`, path);
                }
                const n = parsed.body || {};
                const title = String(n.title || "").trim();
                const category = String(n.category || "").trim();
                const content = String(n.content || "").trim();
                const pubNow = Boolean(n.publishImmediately);
                const shouldPublish = pubNow && !existing.published;
                const pubAt = shouldPublish ? new Date().toISOString() : existing.published_at;
                await env.DB.prepare(
                    "UPDATE news_items SET title = ?, category = ?, content = ?, published = ?, published_at = ? WHERE id = ?"
                )
                    .bind(title, category, content, existing.published || pubNow ? 1 : 0, pubAt, id)
                    .run();
                if (shouldPublish) {
                    await recordBroadcast(env, title);
                }
                const updated = await env.DB.prepare("SELECT * FROM news_items WHERE id = ?").bind(id).first();
                return json(mapNews(updated));
            }
            if (method === "DELETE") {
                if (caller.role !== "ADMIN") {
                    return apiError(403, "FORBIDDEN", `Role ${caller.role} is not permitted to access this resource.`, path);
                }
                const res = await env.DB.prepare("DELETE FROM news_items WHERE id = ?").bind(id).run();
                return res.meta.changes ? new Response(null, { status: 204 }) : apiError(404, "NOT_FOUND", `News not found with id: ${id}`, path);
            }
        }

        // Events
        if (path === "/api/admin/events" && method === "GET") {
            const rows = await env.DB.prepare("SELECT * FROM events ORDER BY event_date ASC, id ASC").all();
            return json((rows.results || []).map(mapEvent));
        }
        if (path === "/api/admin/events" && method === "POST") {
            const parsed = await readJsonBody(request, path);
            if (parsed.error) return parsed.error;
            const e = parsed.body || {};
            const title = String(e.title || "").trim();
            const location = String(e.location || "").trim();
            const description = String(e.description || "").trim();
            const eventDate = String(e.eventDate || "").trim();
            const pubNow = Boolean(e.publishImmediately);
            if (title.length < 3 || location.length < 2 || description.length < 5 || !eventDate) {
                return apiError(400, "VALIDATION_FAILED", "Event title, location, description, and eventDate required.", path);
            }
            const now = new Date().toISOString();
            const res = await env.DB.prepare(
                "INSERT INTO events (title, location, description, event_date, published, published_at) VALUES (?, ?, ?, ?, ?, ?)"
            )
                .bind(title, location, description, eventDate, pubNow ? 1 : 0, pubNow ? now : null)
                .run();
            const row = await env.DB.prepare("SELECT * FROM events WHERE id = ?").bind(res.meta.last_row_id).first();
            return json(mapEvent(row), 201);
        }
        match = path.match(/^\/api\/admin\/events\/(\d+)\/publish$/);
        if (match && method === "POST") {
            const id = Number(match[1]);
            const existing = await env.DB.prepare("SELECT * FROM events WHERE id = ?").bind(id).first();
            if (!existing) {
                return apiError(404, "NOT_FOUND", `Event not found with id: ${id}`, path);
            }
            const pubAt = existing.published_at || new Date().toISOString();
            await env.DB.prepare("UPDATE events SET published = 1, published_at = ? WHERE id = ?").bind(pubAt, id).run();
            const updated = await env.DB.prepare("SELECT * FROM events WHERE id = ?").bind(id).first();
            return json(mapEvent(updated));
        }
        match = path.match(/^\/api\/admin\/events\/(\d+)$/);
        if (match) {
            const id = Number(match[1]);
            if (method === "PUT") {
                const parsed = await readJsonBody(request, path);
                if (parsed.error) return parsed.error;
                const existing = await env.DB.prepare("SELECT * FROM events WHERE id = ?").bind(id).first();
                if (!existing) {
                    return apiError(404, "NOT_FOUND", `Event not found with id: ${id}`, path);
                }
                const e = parsed.body || {};
                const title = String(e.title || "").trim();
                const location = String(e.location || "").trim();
                const description = String(e.description || "").trim();
                const eventDate = String(e.eventDate || "").trim();
                const pubNow = Boolean(e.publishImmediately);
                const pubAt = pubNow && !existing.published ? new Date().toISOString() : existing.published_at;
                await env.DB.prepare(
                    "UPDATE events SET title = ?, location = ?, description = ?, event_date = ?, published = ?, published_at = ? WHERE id = ?"
                )
                    .bind(title, location, description, eventDate, existing.published || pubNow ? 1 : 0, pubAt, id)
                    .run();
                const updated = await env.DB.prepare("SELECT * FROM events WHERE id = ?").bind(id).first();
                return json(mapEvent(updated));
            }
            if (method === "DELETE") {
                if (caller.role !== "ADMIN") {
                    return apiError(403, "FORBIDDEN", `Role ${caller.role} is not permitted to access this resource.`, path);
                }
                const res = await env.DB.prepare("DELETE FROM events WHERE id = ?").bind(id).run();
                return res.meta.changes ? new Response(null, { status: 204 }) : apiError(404, "NOT_FOUND", `Event not found with id: ${id}`, path);
            }
        }

        // Inquiries
        if (path === "/api/admin/inquiries" && method === "GET") {
            const rows = await env.DB.prepare("SELECT * FROM inquiries ORDER BY created_at DESC, id DESC").all();
            return json((rows.results || []).map(mapInquiry));
        }
        match = path.match(/^\/api\/admin\/inquiries\/(\d+)\/status$/);
        if (match && (method === "PATCH" || method === "PUT")) {
            const id = Number(match[1]);
            const parsed = await readJsonBody(request, path);
            if (parsed.error) return parsed.error;
            const status = String(parsed.body?.status || "").trim();
            if (!["NEW", "IN_REVIEW", "RESOLVED"].includes(status)) {
                return apiError(400, "VALIDATION_FAILED", "Status must be NEW, IN_REVIEW, or RESOLVED.", path);
            }
            const res = await env.DB.prepare("UPDATE inquiries SET status = ? WHERE id = ?").bind(status, id).run();
            if (!res.meta.changes) {
                return apiError(404, "NOT_FOUND", `Inquiry not found with id: ${id}`, path);
            }
            const updated = await env.DB.prepare("SELECT * FROM inquiries WHERE id = ?").bind(id).first();
            return json(mapInquiry(updated));
        }

        // Broadcast / Audit status
        if (path === "/api/admin/notifications/status" && method === "GET") {
            const [broadcastRow, logs] = await Promise.all([
                env.DB.prepare("SELECT value FROM app_meta WHERE key = 'total_broadcasts_sent'").first(),
                env.DB.prepare("SELECT entry FROM audit_log ORDER BY id DESC LIMIT 25").all()
            ]);
            const entries = (logs.results || []).map((r) => r.entry).reverse();
            return json({
                socketServerRunning: false,
                port: 9090,
                connectedClientCount: 0,
                connectedClientIds: [],
                totalBroadcastsSent: Number(broadcastRow?.value || 0),
                asyncAuditCompletedCount: entries.length,
                recentAuditLog: entries
            });
        }

        // Users (ADMIN only)
        if (path === "/api/admin/users" || path.startsWith("/api/admin/users/")) {
            if (caller.role !== "ADMIN") {
                return apiError(403, "FORBIDDEN", `Role ${caller.role} is not permitted to access this resource.`, path);
            }
            if (path === "/api/admin/users" && method === "GET") {
                const rows = await env.DB.prepare("SELECT * FROM users ORDER BY id").all();
                return json(
                    (rows.results || []).map((u) => ({
                        id: u.id,
                        fullName: u.full_name,
                        email: u.email,
                        role: u.role,
                        displayBadge: computeDisplayBadge(u),
                        accessSummary: computeAccessSummary(u)
                    }))
                );
            }
            if (path === "/api/admin/users" && method === "POST") {
                const parsed = await readJsonBody(request, path);
                if (parsed.error) return parsed.error;
                const u = parsed.body || {};
                const fullName = String(u.fullName || "").trim();
                const email = String(u.email || "").trim().toLowerCase();
                const password = String(u.password || "");
                const role = String(u.role || "").trim();
                const detail = String(u.detail || "").trim();
                if (fullName.length < 2 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) || password.length < 6 || !["ADMIN", "EDITOR", "CUSTOMER"].includes(role)) {
                    return apiError(400, "VALIDATION_FAILED", "Valid fullName, email, password (>=6), and role required.", path);
                }
                const dup = await env.DB.prepare("SELECT id FROM users WHERE LOWER(email) = ?").bind(email).first();
                if (dup) {
                    return apiError(400, "INVALID_DOMAIN_DATA", "An account with this email already exists.", path);
                }
                const hash = await hashPassword(password);
                const res = await env.DB.prepare(
                    `INSERT INTO users (user_type, full_name, email, password_hash, role, admin_level, assigned_beat, organization_name)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?)`
                )
                    .bind(
                        role,
                        fullName,
                        email,
                        hash,
                        role,
                        role === "ADMIN" ? detail || "SYSTEM_ADMIN" : null,
                        role === "EDITOR" ? detail || "Corporate News & Events" : null,
                        role === "CUSTOMER" ? detail || "Independent Partner" : null
                    )
                    .run();
                const created = await env.DB.prepare("SELECT * FROM users WHERE id = ?").bind(res.meta.last_row_id).first();
                return json(
                    {
                        id: created.id,
                        fullName: created.full_name,
                        email: created.email,
                        role: created.role,
                        displayBadge: computeDisplayBadge(created),
                        accessSummary: computeAccessSummary(created)
                    },
                    201
                );
            }
            match = path.match(/^\/api\/admin\/users\/(\d+)$/);
            if (match && method === "DELETE") {
                const id = Number(match[1]);
                const res = await env.DB.prepare("DELETE FROM users WHERE id = ?").bind(id).run();
                return res.meta.changes ? new Response(null, { status: 204 }) : apiError(404, "NOT_FOUND", `User not found with id: ${id}`, path);
            }
        }
    }

    return apiError(404, "NOT_FOUND", `No endpoint matched ${method} ${path}`, path);
}

export default {
    async fetch(request, env) {
        const url = new URL(request.url);
        const path = url.pathname;
        console.log(JSON.stringify({ message: "incoming request", method: request.method, path }));

        try {
            if (path.startsWith("/api/")) {
                return await handleApi(request, env, url);
            }
            if (path === "/admin" || path === "/admin/") {
                return env.ASSETS.fetch(new URL("/admin.html", url));
            }
            if (path === "/favicon.ico") {
                return env.ASSETS.fetch(new URL("/favicon.svg", url));
            }
            return env.ASSETS.fetch(request);
        } catch (err) {
            console.error(
                JSON.stringify({
                    message: "unhandled worker error",
                    path,
                    error: err instanceof Error ? err.message : String(err)
                })
            );
            return apiError(500, "INTERNAL_ERROR", "Unexpected server error.", path);
        }
    }
};
