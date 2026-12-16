(() => {
    "use strict";

    const VALID_ROUTES = new Set(["home", "about", "businesses", "brands", "news", "careers", "contact"]);
    const state = {
        divisions: [],
        brands: [],
        products: [],
        news: [],
        events: [],
        departments: []
    };

    const $ = (selector) => document.querySelector(selector);
    const $$ = (selector) => Array.from(document.querySelectorAll(selector));

    function escapeHtml(value) {
        if (value === null || value === undefined) {
            return "";
        }
        return String(value)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function formatCurrency(amount) {
        const num = Number(amount);
        if (Number.isNaN(num)) {
            return escapeHtml(amount);
        }
        return "BDT " + num.toLocaleString("en-US", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    }

    function formatDate(isoString) {
        if (!isoString) {
            return "Upcoming";
        }
        const parsed = new Date(isoString);
        if (Number.isNaN(parsed.getTime())) {
            return escapeHtml(isoString);
        }
        return parsed.toLocaleDateString("en-US", { year: "numeric", month: "short", day: "numeric" });
    }

    async function apiFetch(url, options = {}) {
        const response = await fetch(url, {
            headers: {
                Accept: "application/json",
                ...(options.body ? { "Content-Type": "application/json" } : {}),
                ...(options.headers || {})
            },
            ...options
        });
        const text = await response.text();
        let data = null;
        if (text) {
            try {
                data = JSON.parse(text);
            } catch {
                data = { message: text };
            }
        }
        if (!response.ok) {
            const err = new Error(data?.message || `Request failed (${response.status})`);
            err.status = response.status;
            err.payload = data;
            throw err;
        }
        return data;
    }

    let bsModalInstance = null;
    function showDetailModal(badgeText, titleText, bodyHtml) {
        const modalEl = $("#detailModal");
        $("#detailModalBadge").textContent = badgeText || "Overview";
        $("#detailModalLabel").textContent = titleText || "Details";
        $("#detailModalBody").innerHTML = bodyHtml;

        if (window.bootstrap && window.bootstrap.Modal) {
            bsModalInstance = bsModalInstance || window.bootstrap.Modal.getOrCreateInstance(modalEl);
            bsModalInstance.show();
        } else {
            modalEl.classList.add("show");
            modalEl.style.display = "block";
            modalEl.removeAttribute("aria-hidden");
        }
    }

    function hideDetailModal() {
        const modalEl = $("#detailModal");
        if (window.bootstrap && window.bootstrap.Modal && bsModalInstance) {
            bsModalInstance.hide();
        } else {
            modalEl.classList.remove("show");
            modalEl.style.display = "none";
            modalEl.setAttribute("aria-hidden", "true");
        }
    }

    function collapseMobileNavbar() {
        const collapseEl = $("#mainNavCollapse");
        if (!collapseEl || !collapseEl.classList.contains("show")) {
            return;
        }
        if (window.bootstrap && window.bootstrap.Collapse) {
            window.bootstrap.Collapse.getOrCreateInstance(collapseEl).hide();
        } else {
            collapseEl.classList.remove("show");
        }
    }

    function navigateTo(route, pushHash = true) {
        const target = VALID_ROUTES.has(route) ? route : "home";
        $$(".corp-page").forEach((section) => {
            section.classList.toggle("corp-hidden", section.dataset.page !== target);
        });
        $$(".corp-navbar .nav-link[data-route]").forEach((link) => {
            link.classList.toggle("active", link.dataset.route === target);
        });
        if (pushHash && window.location.hash !== `#${target}`) {
            window.location.hash = target;
        }
        collapseMobileNavbar();
        window.scrollTo({ top: 0, behavior: "smooth" });
    }

    function sectorIconSvg(index) {
        const icons = [
            `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/><path d="M9 12h6M12 9v6"/></svg>`,
            `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"/><line x1="3" y1="6" x2="21" y2="6"/></svg>`,
            `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 22V12"/><path d="M12 12C12 7 7 4 3 5c0 4 3 8 9 7z"/><path d="M12 12c0-5 5-8 9-7 0 4-3 8-9 7z"/></svg>`,
            `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="1" y="3" width="15" height="13" rx="2"/><polygon points="16 8 20 8 23 11 23 16 16 16 16 8"/><circle cx="5.5" cy="18.5" r="2.5"/><circle cx="18.5" cy="18.5" r="2.5"/></svg>`
        ];
        return icons[index % icons.length];
    }

    function bannerVariant(index) {
        const variants = ["", "corp-visual-banner--dark", "corp-visual-banner--warm"];
        return variants[index % variants.length];
    }

    function updateSummaryMetrics() {
        const divTotal = String(state.divisions.length);
        const brandTotal = String(state.brands.length);
        const prodTotal = String(state.products.length);
        const eventTotal = String(state.events.length);
        const deptTotal = String(state.departments.length);

        $("#hero-stat-divisions").textContent = divTotal;
        $("#hero-stat-products").textContent = prodTotal;
        $("#about-badge-brands").textContent = `${brandTotal}+`;

        $("#stat-bar-divisions").textContent = divTotal;
        $("#stat-bar-brands").textContent = brandTotal;
        $("#stat-bar-products").textContent = prodTotal;
        $("#stat-bar-events").textContent = eventTotal;

        $("#about-stat-divisions").textContent = divTotal;
        $("#about-stat-brands").textContent = brandTotal;
        $("#about-stat-products").textContent = prodTotal;
        $("#about-stat-departments").textContent = deptTotal;
        $("#about-stat-events").textContent = eventTotal;
    }

    function renderDivisions() {
        const homeGrid = $("#home-divisions-grid");
        const bizList = $("#businesses-list");

        if (!state.divisions.length) {
            const empty = `<div class="col-12"><div class="alert alert-light border">No divisions available.</div></div>`;
            homeGrid.innerHTML = empty;
            bizList.innerHTML = empty;
            return;
        }

        homeGrid.innerHTML = state.divisions.map((div, idx) => `
            <div class="col-md-6 col-xl-3">
                <div class="corp-card corp-card-interactive p-4 h-100 d-flex flex-column">
                    <span class="corp-icon-box mb-3" aria-hidden="true">${sectorIconSvg(idx)}</span>
                    <h3 class="h6 fw-bold mb-2">${escapeHtml(div.name)}</h3>
                    <p class="small text-muted flex-grow-1 mb-3">${escapeHtml(div.sectorSummary)}</p>
                    <div class="d-flex justify-content-between align-items-center pt-2 border-top small">
                        <span class="text-muted">${div.brands.length} Brand(s)</span>
                        <button type="button" class="btn btn-link btn-sm p-0 text-decoration-none fw-semibold text-accent-orange filter-division-btn" data-division-id="${div.id}">
                            Learn More &rarr;
                        </button>
                    </div>
                </div>
            </div>
        `).join("");

        bizList.innerHTML = state.divisions.map((div, idx) => {
            const brandBadges = div.brands.length
                ? div.brands.map((b) => `
                    <button type="button" class="btn btn-sm btn-outline-charcoal py-1 px-3 filter-brand-btn" data-brand-id="${b.id}" data-division-id="${div.id}">
                        ${escapeHtml(b.name)} <span class="badge corp-badge-orange ms-1 tabular-nums">${b.productCount}</span>
                    </button>
                `).join("")
                : `<span class="text-muted small">No brands assigned yet.</span>`;

            return `
                <div class="col-lg-6">
                    <div class="corp-card p-4 h-100 d-flex flex-column">
                        <div class="corp-visual-banner ${bannerVariant(idx)} mb-3">
                            <div class="d-flex justify-content-between align-items-center">
                                <span class="badge bg-white text-dark">${escapeHtml(div.code)}</span>
                                <span class="small fw-medium" style="opacity: 0.85;">Head: ${escapeHtml(div.headName)}</span>
                            </div>
                            <h2 class="h4 fw-bold mb-0">${escapeHtml(div.name)}</h2>
                        </div>
                        <p class="text-muted mb-3">${escapeHtml(div.sectorSummary)}</p>
                        <div class="mb-3 flex-grow-1">
                            <div class="small fw-semibold text-uppercase text-muted mb-2">Division Brands</div>
                            <div class="d-flex flex-wrap gap-2">${brandBadges}</div>
                        </div>
                        <div class="d-flex justify-content-between align-items-center pt-3 border-top">
                            <button type="button" class="btn btn-sm btn-outline-charcoal inspect-division-btn" data-division-id="${div.id}">
                                Division Overview
                            </button>
                            <button type="button" class="btn btn-sm btn-orange-pill filter-division-btn" data-division-id="${div.id}">
                                <span>View Products</span>
                                <span class="btn-arrow-circle" aria-hidden="true">&rarr;</span>
                            </button>
                        </div>
                    </div>
                </div>
            `;
        }).join("");
    }

    function renderHomeFeaturedProducts() {
        const container = $("#home-featured-products");
        const sample = state.products.slice(0, 3);
        if (!sample.length) {
            container.innerHTML = `<div class="col-12 text-muted small">No products available.</div>`;
            return;
        }
        container.innerHTML = sample.map((p, idx) => `
            <div class="col-md-4">
                <div class="corp-card corp-card-interactive p-4 h-100 d-flex flex-column">
                    <div class="corp-visual-banner ${bannerVariant(idx)} mb-3">
                        <span class="badge bg-white text-dark align-self-start">${escapeHtml(p.brandName || "Portfolio")}</span>
                        <div class="fw-bold fs-5">${escapeHtml(p.name)}</div>
                    </div>
                    <p class="small text-muted flex-grow-1 mb-3">${escapeHtml(p.description)}</p>
                    <div class="d-flex justify-content-between align-items-center pt-2 border-top">
                        <span class="fw-bold tabular-nums">${formatCurrency(p.price)}</span>
                        <button type="button" class="btn btn-link btn-sm p-0 text-decoration-none fw-semibold text-accent-orange view-product-detail-btn" data-product-id="${p.id}">
                            View Details &rarr;
                        </button>
                    </div>
                </div>
            </div>
        `).join("");
    }

    function populateCatalogFilters() {
        const divSelect = $("#catalog-division-filter");
        const currentDiv = divSelect.value;
        divSelect.innerHTML = `<option value="">All Business Sectors</option>` +
            state.divisions.map((d) => `<option value="${d.id}">${escapeHtml(d.name)}</option>`).join("");
        if (currentDiv) {
            divSelect.value = currentDiv;
        }
        syncBrandDropdown();
    }

    function syncBrandDropdown() {
        const divId = $("#catalog-division-filter").value;
        const brandSelect = $("#catalog-brand-filter");
        const prevBrand = brandSelect.value;
        const allowedBrands = divId
            ? state.brands.filter((b) => String(b.divisionId) === String(divId))
            : state.brands;

        brandSelect.innerHTML = `<option value="">All Brands</option>` +
            allowedBrands.map((b) => `<option value="${b.id}">${escapeHtml(b.name)}</option>`).join("");
        brandSelect.value = allowedBrands.some((b) => String(b.id) === String(prevBrand)) ? prevBrand : "";
    }

    function renderCatalog(brandsToShow, productsToShow) {
        $("#brands-count-badge").textContent = String(brandsToShow.length);
        $("#products-count-badge").textContent = String(productsToShow.length);

        const brandsGrid = $("#brands-grid");
        brandsGrid.innerHTML = brandsToShow.length
            ? brandsToShow.map((brand) => `
                <div class="col-md-6 col-lg-4">
                    <div class="corp-card corp-card-interactive p-4 h-100 d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                            <div>
                                <span class="badge corp-badge-orange mb-1">${escapeHtml(brand.divisionName || "Sector")}</span>
                                <h3 class="h5 fw-bold mb-0">${escapeHtml(brand.name)}</h3>
                            </div>
                            <span class="badge corp-badge-dark tabular-nums">${(brand.products || []).length} Items</span>
                        </div>
                        <p class="small text-muted flex-grow-1 mb-3">${escapeHtml(brand.tagline)}</p>
                        <div class="d-flex justify-content-between align-items-center pt-2 border-top">
                            <small class="text-muted">${escapeHtml(brand.originCountry)}</small>
                            <div class="d-flex gap-2">
                                <button type="button" class="btn btn-sm btn-outline-charcoal py-1 px-3 view-brand-detail-btn" data-brand-id="${brand.id}">Overview</button>
                                <button type="button" class="btn btn-sm btn-dark-pill py-1 px-3 select-brand-filter-btn" data-brand-id="${brand.id}">Filter</button>
                            </div>
                        </div>
                    </div>
                </div>
            `).join("")
            : `<div class="col-12"><div class="alert alert-light border mb-0">No brands match the selected filter.</div></div>`;

        const productsGrid = $("#products-grid");
        productsGrid.innerHTML = productsToShow.length
            ? productsToShow.map((product) => `
                <div class="col-md-6 col-lg-4">
                    <div class="corp-card corp-card-interactive p-4 h-100 d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="badge corp-badge-orange">${escapeHtml(product.sku)}</span>
                            <span class="badge ${product.active ? "text-bg-success" : "text-bg-secondary"}">${product.active ? "In Stock" : "Unavailable"}</span>
                        </div>
                        <h3 class="h5 fw-bold mb-1">${escapeHtml(product.name)}</h3>
                        <div class="small text-muted mb-2">${escapeHtml(product.brandName || "Aegis Portfolio")} &middot; ${escapeHtml(product.unit)}</div>
                        <p class="small text-muted flex-grow-1 mb-3">${escapeHtml(product.description)}</p>
                        <div class="d-flex justify-content-between align-items-center pt-3 border-top">
                            <div>
                                <div class="fw-bold text-dark tabular-nums">${formatCurrency(product.price)}</div>
                                <small class="text-muted tabular-nums">${product.stockQuantity} units available</small>
                            </div>
                            <button type="button" class="btn btn-sm btn-outline-charcoal py-1 px-3 view-product-detail-btn" data-product-id="${product.id}">
                                View Details
                            </button>
                        </div>
                    </div>
                </div>
            `).join("")
            : `<div class="col-12"><div class="alert alert-light border mb-0">No products matched your search criteria.</div></div>`;
    }

    async function applyCatalogFilter() {
        const search = $("#catalog-search-input").value.trim();
        const divisionId = $("#catalog-division-filter").value;
        const brandId = $("#catalog-brand-filter").value;

        const params = new URLSearchParams();
        if (brandId) {
            params.set("brandId", brandId);
        }
        if (search) {
            params.set("search", search);
        }
        const query = params.toString();
        const fetchedProducts = await apiFetch(`/api/products${query ? `?${query}` : ""}`);

        const allowedBrandIds = new Set(
            state.brands
                .filter((b) => !divisionId || String(b.divisionId) === String(divisionId))
                .map((b) => b.id)
        );

        const filteredProducts = fetchedProducts.filter((p) => !divisionId || allowedBrandIds.has(p.brandId));
        const lowerSearch = search.toLowerCase();
        const filteredBrands = state.brands.filter((b) => {
            if (divisionId && String(b.divisionId) !== String(divisionId)) {
                return false;
            }
            if (brandId && String(b.id) !== String(brandId)) {
                return false;
            }
            if (lowerSearch) {
                const matchBrand = b.name.toLowerCase().includes(lowerSearch) || b.tagline.toLowerCase().includes(lowerSearch);
                const matchProduct = filteredProducts.some((p) => p.brandId === b.id);
                return matchBrand || matchProduct;
            }
            return true;
        });

        renderCatalog(filteredBrands, filteredProducts);
    }

    function renderHomeUpdates() {
        const homeNews = $("#home-news-grid");
        const topNews = state.news.slice(0, 4);
        homeNews.innerHTML = topNews.length
            ? topNews.map((item) => `
                <div class="col-md-6">
                    <div class="corp-card corp-card-interactive p-4 h-100 d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="badge corp-badge-orange">${escapeHtml(item.category)}</span>
                            <small class="text-muted">${formatDate(item.publishedAt || item.createdAt)}</small>
                        </div>
                        <h3 class="h6 fw-bold mb-2">${escapeHtml(item.title)}</h3>
                        <p class="small text-muted flex-grow-1 mb-3">${escapeHtml(item.content.slice(0, 120))}${item.content.length > 120 ? "..." : ""}</p>
                        <button type="button" class="btn btn-link btn-sm p-0 align-self-start text-decoration-none fw-semibold text-accent-orange view-news-detail-btn" data-news-id="${item.id}">
                            Read Story &rarr;
                        </button>
                    </div>
                </div>
            `).join("")
            : `<div class="col-12 text-muted small">No published news available.</div>`;

        const homeEvents = $("#home-events-list");
        const topEvents = state.events.slice(0, 4);
        homeEvents.innerHTML = topEvents.length
            ? topEvents.map((ev) => `
                <div class="p-3 rounded-3 border bg-light">
                    <div class="d-flex justify-content-between align-items-center mb-1">
                        <span class="badge corp-badge-orange tabular-nums">${formatDate(ev.eventDate)}</span>
                        <small class="text-muted text-truncate ms-2">${escapeHtml(ev.location)}</small>
                    </div>
                    <div class="fw-semibold mb-1">${escapeHtml(ev.title)}</div>
                    <button type="button" class="btn btn-link btn-sm p-0 text-decoration-none fw-semibold text-accent-orange view-event-detail-btn" data-event-id="${ev.id}">
                        Event Details &rarr;
                    </button>
                </div>
            `).join("")
            : `<div class="text-muted small">No upcoming events scheduled.</div>`;
    }

    function populateNewsCategories() {
        const categories = Array.from(new Set(state.news.map((n) => n.category).filter(Boolean))).sort();
        const select = $("#news-category-filter");
        const current = select.value;
        select.innerHTML = `<option value="">All Categories</option>` +
            categories.map((c) => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
        if (categories.includes(current)) {
            select.value = current;
        }
    }

    function renderNewsAndEvents(newsItems, eventItems) {
        $("#news-count-badge").textContent = String(newsItems.length);
        $("#events-count-badge").textContent = String(eventItems.length);

        const newsGrid = $("#news-grid");
        newsGrid.innerHTML = newsItems.length
            ? newsItems.map((n) => `
                <div class="col-md-6">
                    <div class="corp-card corp-card-interactive p-4 h-100 d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="badge corp-badge-orange">${escapeHtml(n.category)}</span>
                            <small class="text-muted">${formatDate(n.publishedAt || n.createdAt)}</small>
                        </div>
                        <h3 class="h5 fw-bold mb-2">${escapeHtml(n.title)}</h3>
                        <p class="small text-muted flex-grow-1 mb-3">${escapeHtml(n.content.slice(0, 155))}${n.content.length > 155 ? "..." : ""}</p>
                        <div class="d-flex justify-content-between align-items-center pt-2 border-top small">
                            <span class="text-muted">By ${escapeHtml(n.authorName)}</span>
                            <button type="button" class="btn btn-sm btn-outline-charcoal py-1 px-3 view-news-detail-btn" data-news-id="${n.id}">Read More</button>
                        </div>
                    </div>
                </div>
            `).join("")
            : `<div class="col-12"><div class="alert alert-light border mb-0">No press releases matched your search.</div></div>`;

        const eventsList = $("#events-list");
        eventsList.innerHTML = eventItems.length
            ? eventItems.map((ev) => `
                <div class="corp-card corp-card-interactive p-4">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <span class="badge corp-badge-orange tabular-nums">${formatDate(ev.eventDate)}</span>
                        <span class="badge corp-badge-dark">Scheduled</span>
                    </div>
                    <h3 class="h6 fw-bold mb-1">${escapeHtml(ev.title)}</h3>
                    <div class="small text-muted mb-2">${escapeHtml(ev.location)}</div>
                    <p class="small text-muted mb-3">${escapeHtml(ev.description)}</p>
                    <button type="button" class="btn btn-sm btn-outline-charcoal py-1 px-3 view-event-detail-btn" data-event-id="${ev.id}">View Details</button>
                </div>
            `).join("")
            : `<div class="alert alert-light border mb-0">No upcoming events scheduled.</div>`;
    }

    async function applyNewsFilter() {
        const keyword = $("#news-search-input").value.trim();
        const category = $("#news-category-filter").value;
        const params = new URLSearchParams();
        if (keyword) {
            params.set("keyword", keyword);
        }
        if (category) {
            params.set("category", category);
        }
        const qs = params.toString();
        const filteredNews = (keyword || category)
            ? await apiFetch(`/api/news/search?${qs}`)
            : state.news;
        renderNewsAndEvents(filteredNews, state.events);
    }

    function initials(name) {
        return String(name || "AC")
            .split(/\s+/)
            .filter((part) => !part.endsWith("."))
            .slice(0, 2)
            .map((p) => p[0]?.toUpperCase() || "")
            .join("") || "AC";
    }

    function renderCareersAndLeadership() {
        const leadershipGrid = $("#leadership-grid");
        leadershipGrid.innerHTML = state.divisions.length
            ? state.divisions.map((div) => `
                <div class="col-md-6 col-lg-3">
                    <div class="corp-card p-3 h-100">
                        <div class="d-flex align-items-center gap-3 mb-2">
                            <span class="corp-avatar">${escapeHtml(initials(div.headName))}</span>
                            <div>
                                <div class="fw-bold">${escapeHtml(div.headName)}</div>
                                <small class="text-accent-orange fw-semibold">Division Head</small>
                            </div>
                        </div>
                        <div class="small text-muted">${escapeHtml(div.name)}</div>
                    </div>
                </div>
            `).join("")
            : `<div class="col-12 text-muted small">No leadership directory records available.</div>`;

        const deptGrid = $("#departments-grid");
        deptGrid.innerHTML = state.departments.length
            ? state.departments.map((dept) => `
                <div class="col-lg-4">
                    <div class="corp-card p-4 h-100">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="badge corp-badge-orange">${escapeHtml(dept.code)}</span>
                            <small class="text-muted">${escapeHtml(dept.location)}</small>
                        </div>
                        <h3 class="h5 fw-bold mb-3">${escapeHtml(dept.name)}</h3>
                        <div class="d-flex flex-column gap-2">
                            ${(dept.employees || []).map((emp) => `
                                <div class="p-3 rounded-3 bg-light border small">
                                    <div class="d-flex justify-content-between">
                                        <strong>${escapeHtml(emp.fullName)}</strong>
                                        <span class="text-muted">${escapeHtml(emp.employeeCode)}</span>
                                    </div>
                                    <div class="text-muted">${escapeHtml(emp.jobTitle)}</div>
                                    <div class="text-muted" style="font-size: 0.78rem;">${escapeHtml(emp.email)}</div>
                                </div>
                            `).join("")}
                        </div>
                    </div>
                </div>
            `).join("")
            : `<div class="col-12 text-muted small">No departments available.</div>`;
    }

    async function openDivisionModal(id) {
        const div = await apiFetch(`/api/divisions/${id}`);
        const brandsHtml = (div.brands || []).length
            ? div.brands.map((b) => `
                <li class="list-group-item d-flex justify-content-between align-items-center">
                    <div>
                        <div class="fw-semibold">${escapeHtml(b.name)}</div>
                        <small class="text-muted">${escapeHtml(b.tagline)}</small>
                    </div>
                    <span class="badge corp-badge-orange tabular-nums">${b.productCount} product(s)</span>
                </li>
            `).join("")
            : `<li class="list-group-item text-muted">No brands assigned.</li>`;

        showDetailModal(div.code, div.name, `
            <p class="text-muted">${escapeHtml(div.sectorSummary)}</p>
            <div class="p-3 bg-light rounded-3 border mb-3 small">
                <strong>Division Head:</strong> ${escapeHtml(div.headName)}
            </div>
            <h3 class="h6 fw-bold mb-2">Portfolio Brands</h3>
            <ul class="list-group">${brandsHtml}</ul>
        `);
    }

    async function openBrandModal(id) {
        const brand = await apiFetch(`/api/brands/${id}`);
        const productsHtml = (brand.products || []).length
            ? brand.products.map((p) => `
                <div class="p-3 border rounded-3 mb-2">
                    <div class="d-flex justify-content-between align-items-center">
                        <strong>${escapeHtml(p.name)}</strong>
                        <span class="badge corp-badge-orange">${escapeHtml(p.sku)}</span>
                    </div>
                    <div class="small text-muted my-1">${escapeHtml(p.description)}</div>
                    <div class="small fw-semibold tabular-nums">${formatCurrency(p.price)} &middot; ${escapeHtml(p.unit)} &middot; Stock: ${p.stockQuantity}</div>
                </div>
            `).join("")
            : `<div class="text-muted small">No products registered under this brand yet.</div>`;

        showDetailModal(brand.divisionName || "Brand", brand.name, `
            <p class="lead fs-6">${escapeHtml(brand.tagline)}</p>
            <p class="small text-muted mb-3"><strong>Origin:</strong> ${escapeHtml(brand.originCountry)}</p>
            <h3 class="h6 fw-bold mb-2">Products Under This Brand</h3>
            ${productsHtml}
        `);
    }

    async function openProductModal(id) {
        const p = await apiFetch(`/api/products/${id}`);
        showDetailModal(p.sku, p.name, `
            <div class="row g-3 mb-3">
                <div class="col-sm-6">
                    <div class="p-3 bg-light rounded-3 border">
                        <small class="text-muted d-block">Brand</small>
                        <strong>${escapeHtml(p.brandName || "Aegis Portfolio")}</strong>
                    </div>
                </div>
                <div class="col-sm-6">
                    <div class="p-3 bg-light rounded-3 border">
                        <small class="text-muted d-block">Unit Price</small>
                        <strong class="tabular-nums">${formatCurrency(p.price)} / ${escapeHtml(p.unit)}</strong>
                    </div>
                </div>
                <div class="col-sm-6">
                    <div class="p-3 bg-light rounded-3 border">
                        <small class="text-muted d-block">Available Stock</small>
                        <strong class="tabular-nums">${p.stockQuantity} units</strong>
                    </div>
                </div>
                <div class="col-sm-6">
                    <div class="p-3 bg-light rounded-3 border">
                        <small class="text-muted d-block">Status</small>
                        <strong>${p.active ? "Available for Distribution" : "Currently Unavailable"}</strong>
                    </div>
                </div>
            </div>
            <h3 class="h6 fw-bold">Product Specifications</h3>
            <p class="text-muted mb-4">${escapeHtml(p.description)}</p>
            <button type="button" class="btn btn-orange-pill btn-sm prefill-contact-btn" data-subject="Product Inquiry: ${escapeHtml(p.name)} (${escapeHtml(p.sku)})">
                <span>Request Wholesale Quote</span>
                <span class="btn-arrow-circle" aria-hidden="true">&rarr;</span>
            </button>
        `);
    }

    async function openNewsModal(id) {
        const n = await apiFetch(`/api/news/${id}`);
        showDetailModal(n.category, n.title, `
            <div class="d-flex flex-wrap gap-3 small text-muted mb-3 pb-3 border-bottom">
                <span><strong>Published By:</strong> ${escapeHtml(n.authorName)}</span>
                <span><strong>Date:</strong> ${formatDate(n.publishedAt || n.createdAt)}</span>
            </div>
            <p class="mb-4" style="white-space: pre-line; line-height: 1.75;">${escapeHtml(n.content)}</p>
            <button type="button" class="btn btn-outline-charcoal btn-sm prefill-contact-btn" data-subject="Press Inquiry: ${escapeHtml(n.title)}">
                Contact Media Relations &rarr;
            </button>
        `);
    }

    async function openEventModal(id) {
        const ev = await apiFetch(`/api/events/${id}`);
        showDetailModal(formatDate(ev.eventDate), ev.title, `
            <div class="row g-3 mb-3">
                <div class="col-sm-6">
                    <div class="p-3 bg-light rounded-3 border small">
                        <span class="text-muted d-block">Event Date</span>
                        <strong class="tabular-nums">${formatDate(ev.eventDate)}</strong>
                    </div>
                </div>
                <div class="col-sm-6">
                    <div class="p-3 bg-light rounded-3 border small">
                        <span class="text-muted d-block">Venue</span>
                        <strong>${escapeHtml(ev.location)}</strong>
                    </div>
                </div>
            </div>
            <h3 class="h6 fw-bold">Event Overview</h3>
            <p class="text-muted mb-4" style="line-height: 1.7;">${escapeHtml(ev.description)}</p>
            <button type="button" class="btn btn-orange-pill btn-sm prefill-contact-btn" data-subject="Event Registration: ${escapeHtml(ev.title)}">
                <span>Register / Inquire About Event</span>
                <span class="btn-arrow-circle" aria-hidden="true">&rarr;</span>
            </button>
        `);
    }

    function clearContactValidation() {
        ["contact-name", "contact-email", "contact-org", "contact-subject", "contact-message"].forEach((id) => {
            $(`#${id}`).classList.remove("is-invalid");
        });
    }

    function showContactFeedback(type, html) {
        const box = $("#contact-feedback");
        box.className = `alert alert-${type}`;
        box.innerHTML = html;
        box.classList.remove("d-none");
    }

    async function handleContactSubmit(event) {
        event.preventDefault();
        clearContactValidation();
        $("#contact-feedback").classList.add("d-none");

        const form = event.currentTarget;
        const payload = {
            senderName: $("#contact-name").value.trim(),
            senderEmail: $("#contact-email").value.trim(),
            organization: $("#contact-org").value.trim(),
            subject: $("#contact-subject").value.trim(),
            message: $("#contact-message").value.trim()
        };

        let localInvalid = false;
        if (payload.senderName.length < 2) {
            $("#contact-name").classList.add("is-invalid");
            localInvalid = true;
        }
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(payload.senderEmail)) {
            $("#contact-email").classList.add("is-invalid");
            localInvalid = true;
        }
        if (payload.subject.length < 3) {
            $("#contact-subject").classList.add("is-invalid");
            localInvalid = true;
        }
        if (payload.message.length < 5) {
            $("#contact-message").classList.add("is-invalid");
            localInvalid = true;
        }
        if (localInvalid) {
            showContactFeedback("danger", "<strong>Please correct the highlighted fields</strong> before submitting your inquiry.");
            return;
        }

        const btn = $("#contact-submit-btn");
        btn.disabled = true;
        try {
            const created = await apiFetch("/api/inquiries", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            showContactFeedback(
                "success",
                `<strong>Thank you! Your inquiry has been received.</strong> Reference <code>#${escapeHtml(created.id)}</code> logged with status <span class="badge text-bg-success">${escapeHtml(created.status)}</span>.`
            );
            form.reset();
        } catch (err) {
            const fieldErrors = err.payload?.fieldErrors;
            const fieldMap = {
                senderName: "#contact-name",
                senderEmail: "#contact-email",
                organization: "#contact-org",
                subject: "#contact-subject",
                message: "#contact-message"
            };
            if (fieldErrors) {
                Object.entries(fieldErrors).forEach(([field, msg]) => {
                    const input = $(fieldMap[field]);
                    const errBox = $(`#err-${field}`);
                    if (input) {
                        input.classList.add("is-invalid");
                    }
                    if (errBox) {
                        errBox.textContent = msg;
                    }
                });
            }
            showContactFeedback("danger", `<strong>Unable to submit inquiry:</strong> ${escapeHtml(err.message)}`);
        } finally {
            btn.disabled = false;
        }
    }

    async function loadAllPublicData() {
        const [divisions, brands, products, news, events, departments] = await Promise.all([
            apiFetch("/api/divisions"),
            apiFetch("/api/brands"),
            apiFetch("/api/products"),
            apiFetch("/api/news"),
            apiFetch("/api/events"),
            apiFetch("/api/departments")
        ]);

        state.divisions = divisions;
        state.brands = brands;
        state.products = products;
        state.news = news;
        state.events = events;
        state.departments = departments;

        updateSummaryMetrics();
        renderDivisions();
        renderHomeFeaturedProducts();
        populateCatalogFilters();
        renderCatalog(brands, products);
        renderHomeUpdates();
        populateNewsCategories();
        renderNewsAndEvents(news, events);
        renderCareersAndLeadership();
    }

    function bindEvents() {
        document.addEventListener("click", async (event) => {
            const routeTarget = event.target.closest("[data-route]");
            if (routeTarget) {
                event.preventDefault();
                navigateTo(routeTarget.dataset.route);
                return;
            }

            const divFilterBtn = event.target.closest(".filter-division-btn");
            if (divFilterBtn) {
                $("#catalog-division-filter").value = divFilterBtn.dataset.divisionId;
                syncBrandDropdown();
                $("#catalog-brand-filter").value = "";
                await applyCatalogFilter();
                navigateTo("brands");
                return;
            }

            const brandFilterBtn = event.target.closest(".filter-brand-btn, .select-brand-filter-btn");
            if (brandFilterBtn) {
                if (brandFilterBtn.dataset.divisionId) {
                    $("#catalog-division-filter").value = brandFilterBtn.dataset.divisionId;
                    syncBrandDropdown();
                } else {
                    $("#catalog-division-filter").value = "";
                    syncBrandDropdown();
                }
                $("#catalog-brand-filter").value = brandFilterBtn.dataset.brandId;
                await applyCatalogFilter();
                navigateTo("brands");
                return;
            }

            const inspectDivBtn = event.target.closest(".inspect-division-btn");
            if (inspectDivBtn) {
                await openDivisionModal(inspectDivBtn.dataset.divisionId);
                return;
            }

            const brandDetailBtn = event.target.closest(".view-brand-detail-btn");
            if (brandDetailBtn) {
                await openBrandModal(brandDetailBtn.dataset.brandId);
                return;
            }

            const prodDetailBtn = event.target.closest(".view-product-detail-btn");
            if (prodDetailBtn) {
                await openProductModal(prodDetailBtn.dataset.productId);
                return;
            }

            const newsDetailBtn = event.target.closest(".view-news-detail-btn");
            if (newsDetailBtn) {
                await openNewsModal(newsDetailBtn.dataset.newsId);
                return;
            }

            const eventDetailBtn = event.target.closest(".view-event-detail-btn");
            if (eventDetailBtn) {
                await openEventModal(eventDetailBtn.dataset.eventId);
                return;
            }

            const prefillBtn = event.target.closest(".prefill-contact-btn");
            if (prefillBtn) {
                hideDetailModal();
                $("#contact-subject").value = prefillBtn.dataset.subject || "";
                navigateTo("contact");
                $("#contact-name").focus();
                return;
            }

            const applyBtn = event.target.closest(".apply-role-btn");
            if (applyBtn) {
                $("#contact-subject").value = applyBtn.dataset.roleTitle || "";
                navigateTo("contact");
                $("#contact-name").focus();
            }
        });

        $("#catalog-division-filter").addEventListener("change", () => {
            syncBrandDropdown();
            applyCatalogFilter();
        });
        $("#catalog-brand-filter").addEventListener("change", () => applyCatalogFilter());
        $("#catalog-filter-form").addEventListener("submit", (e) => {
            e.preventDefault();
            applyCatalogFilter();
        });
        $("#catalog-reset-btn").addEventListener("click", () => {
            $("#catalog-search-input").value = "";
            $("#catalog-division-filter").value = "";
            syncBrandDropdown();
            $("#catalog-brand-filter").value = "";
            applyCatalogFilter();
        });

        $("#news-filter-form").addEventListener("submit", (e) => {
            e.preventDefault();
            applyNewsFilter();
        });
        $("#news-category-filter").addEventListener("change", () => applyNewsFilter());
        $("#news-reset-btn").addEventListener("click", () => {
            $("#news-search-input").value = "";
            $("#news-category-filter").value = "";
            applyNewsFilter();
        });

        $("#contact-form").addEventListener("submit", handleContactSubmit);
        $("#contact-reset-btn").addEventListener("click", () => {
            clearContactValidation();
            $("#contact-feedback").classList.add("d-none");
        });

        $("#detailModalCloseBtn").addEventListener("click", hideDetailModal);
        $("#detailModalDismissBtn").addEventListener("click", hideDetailModal);

        const toggler = $("#navbar-toggler-btn");
        if (toggler) {
            toggler.addEventListener("click", () => {
                if (!(window.bootstrap && window.bootstrap.Collapse)) {
                    $("#mainNavCollapse").classList.toggle("show");
                }
            });
        }

        window.addEventListener("hashchange", () => {
            const route = window.location.hash.replace(/^#/, "");
            navigateTo(route || "home", false);
        });
    }

    document.addEventListener("DOMContentLoaded", async () => {
        bindEvents();
        const initialRoute = window.location.hash.replace(/^#/, "") || "home";
        navigateTo(initialRoute, false);
        try {
            await loadAllPublicData();
        } catch (err) {
            console.error("Failed to load corporate portal data:", err);
        }
    });
})();
