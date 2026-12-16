package com.corporate.config;

import com.corporate.model.Admin;
import com.corporate.model.Brand;
import com.corporate.model.BusinessDivision;
import com.corporate.model.Department;
import com.corporate.model.Editor;
import com.corporate.model.Employee;
import com.corporate.model.Event;
import com.corporate.model.News;
import com.corporate.model.Product;
import com.corporate.repository.BusinessDivisionRepository;
import com.corporate.repository.DepartmentRepository;
import com.corporate.repository.EventRepository;
import com.corporate.repository.NewsRepository;
import com.corporate.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Demonstrates: Interface implementation (CommandLineRunner), composition persistence, and seed initialization. */
@Component
@ConditionalOnProperty(name = "corporate.portal.demo-seed", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BusinessDivisionRepository divisionRepository;
    private final DepartmentRepository departmentRepository;
    private final NewsRepository newsRepository;
    private final EventRepository eventRepository;

    public DataSeeder(
            UserRepository userRepository,
            BusinessDivisionRepository divisionRepository,
            DepartmentRepository departmentRepository,
            NewsRepository newsRepository,
            EventRepository eventRepository) {
        this.userRepository = userRepository;
        this.divisionRepository = divisionRepository;
        this.departmentRepository = departmentRepository;
        this.newsRepository = newsRepository;
        this.eventRepository = eventRepository;
    }

    // @Override: CommandLineRunner hook executed once application context starts
    @Override
    @Transactional
    public void run(String... args) {
        seedUsers();
        seedDivisionsBrandsAndProducts();
        seedDepartmentsAndEmployees();
        seedNewsAndEvents();
    }

    private void seedUsers() {
        if (this.userRepository.count() > 0) {
            return;
        }
        Admin primaryAdmin = new Admin(
                "Tariq Mahmud",
                "admin@aegisgroup.com",
                PasswordUtil.hashPassword("Admin@123"),
                "SUPER_ADMIN");
        Editor primaryEditor = new Editor(
                "Nusrat Jahan",
                "editor@aegisgroup.com",
                PasswordUtil.hashPassword("Editor@123"),
                "Corporate News & Catalog");
        this.userRepository.saveAll(List.of(primaryAdmin, primaryEditor));
    }

    private void seedDivisionsBrandsAndProducts() {
        if (this.divisionRepository.count() > 0) {
            return;
        }

        BusinessDivision healthcare = new BusinessDivision(
                "DIV-HC",
                "Healthcare & Pharmaceuticals",
                "Quality-certified nutritional supplements, oral hydration therapies, and precision home diagnostic devices.",
                "Dr. Farhana Kabir");
        Brand vitaPure = new Brand("VitaPure Pharma", "Science-guided everyday wellness");
        vitaPure.addProduct(new Product(
                "VP-101", "VitaPure Daily Multivitamin", new BigDecimal("420.00"), 150,
                "30 Tablets", "Balanced 22-nutrient daily formula supporting immunity, energy metabolism, and cellular health."));
        vitaPure.addProduct(new Product(
                "VP-102", "VitaPure Electrolyte Hydration", new BigDecimal("180.00"), 320,
                "10 Sachets", "WHO-aligned oral rehydration salts blend formulated for rapid electrolyte replenishment."));
        Brand mediCare = new Brand("MediCare Diagnostics", "Reliable home health monitoring");
        mediCare.addProduct(new Product(
                "MC-201", "MediCare Digital Thermometer", new BigDecimal("550.00"), 85,
                "1 Unit", "Fast-read clinical digital thermometer with waterproof tip, fever alert, and memory recall."));
        mediCare.addProduct(new Product(
                "MC-202", "MediCare Upper-Arm BP Monitor", new BigDecimal("2850.00"), 45,
                "1 Kit", "Automatic oscillometric blood pressure monitor with wide-range cuff and 90-reading memory."));
        healthcare.addBrand(vitaPure);
        healthcare.addBrand(mediCare);

        BusinessDivision consumer = new BusinessDivision(
                "DIV-CB",
                "Consumer Brands & Home Care",
                "Trusted household hygiene solutions, botanical home care, and single-origin kitchen staples.",
                "Imran Chowdhury");
        Brand freshHome = new Brand("FreshHome Care", "Clean, mindful living essentials");
        freshHome.addProduct(new Product(
                "FH-301", "FreshHome Citrus Surface Sanitizer", new BigDecimal("260.00"), 210,
                "500 ml", "Fast-acting multi-surface disinfectant spray with natural citrus extract and streak-free finish."));
        freshHome.addProduct(new Product(
                "FH-302", "FreshHome Botanical Dish Gel", new BigDecimal("195.00"), 180,
                "400 ml", "Concentrated plant-derived dishwashing liquid engineered to cut grease while staying gentle on hands."));
        Brand pureHarvest = new Brand("PureHarvest Foods", "Wholesome, traceable kitchen staples");
        pureHarvest.addProduct(new Product(
                "PH-401", "PureHarvest Chinigura Aromatic Rice", new BigDecimal("165.00"), 400,
                "1 kg Pack", "Carefully milled aged aromatic Chinigura rice sourced directly from northern partner farms."));
        pureHarvest.addProduct(new Product(
                "PH-402", "PureHarvest Cold-Pressed Mustard Oil", new BigDecimal("310.00"), 240,
                "500 ml", "First-press pure mustard oil extracted at controlled temperatures to preserve aroma and nutrients."));
        consumer.addBrand(freshHome);
        consumer.addBrand(pureHarvest);

        BusinessDivision agribusiness = new BusinessDivision(
                "DIV-AG",
                "Agribusiness & Crop Science",
                "Climate-resilient hybrid seeds, soil nutrition inputs, and field agronomy advisory for growers.",
                "Engr. Shafiqul Islam");
        Brand agroYield = new Brand("AgroYield Seeds", "Resilient harvests for regional growers");
        agroYield.addProduct(new Product(
                "AY-501", "AgroYield Hybrid Paddy Seed", new BigDecimal("490.00"), 140,
                "2 kg Bag", "High-yielding, drought-tolerant paddy seed variety tested across major river basin soil zones."));
        agroYield.addProduct(new Product(
                "AY-502", "AgroYield High-Yield Maize Seed", new BigDecimal("620.00"), 110,
                "2 kg Bag", "Vigorous hybrid maize seed engineered for uniform cob maturity and strong stalk stability."));
        agribusiness.addBrand(agroYield);

        BusinessDivision retail = new BusinessDivision(
                "DIV-RL",
                "Retail & Cold-Chain Logistics",
                "Modern neighborhood retail outlets, sustainable packaging, and temperature-controlled distribution hubs.",
                "Samira Rahman");
        Brand metroMart = new Brand("MetroMart Express", "Everyday neighborhood convenience");
        metroMart.addProduct(new Product(
                "MM-601", "MetroMart Reusable Woven Tote", new BigDecimal("95.00"), 500,
                "1 Bag", "Heavy-duty woven shopping tote designed for zero-plastic daily grocery and pharmacy runs."));
        metroMart.addProduct(new Product(
                "MM-602", "MetroMart Insulated Cold-Pack Bag", new BigDecimal("440.00"), 125,
                "1 Bag", "Thermal-lined carry bag maintaining chilled temperatures for sensitive foods and wellness items."));
        retail.addBrand(metroMart);

        this.divisionRepository.saveAll(List.of(healthcare, consumer, agribusiness, retail));
    }

    private void seedDepartmentsAndEmployees() {
        if (this.departmentRepository.count() > 0) {
            return;
        }

        Department comms = new Department("DEPT-CC", "Corporate Communications", "Dhaka Corporate HQ - Floor 6");
        comms.addEmployee(new Employee(
                "EMP-101", "Nusrat Jahan", "Senior Editorial Lead", "nusrat.jahan@aegisgroup.com"));
        comms.addEmployee(new Employee(
                "EMP-102", "Rafiul Karim", "Media Relations Specialist", "rafiul.karim@aegisgroup.com"));

        Department qa = new Department("DEPT-QA", "Quality Assurance", "Gazipur Manufacturing Complex");
        qa.addEmployee(new Employee(
                "EMP-201", "Dr. Mahmud Hasan", "QA Compliance Manager", "mahmud.hasan@aegisgroup.com"));
        qa.addEmployee(new Employee(
                "EMP-202", "Tasnim Akter", "Microbiology Analyst", "tasnim.akter@aegisgroup.com"));

        Department supplyChain = new Department("DEPT-SC", "Supply Chain & Logistics", "Narayanganj Distribution Hub");
        supplyChain.addEmployee(new Employee(
                "EMP-301", "Kamrul Hossain", "Distribution Coordinator", "kamrul.hossain@aegisgroup.com"));

        this.departmentRepository.saveAll(List.of(comms, qa, supplyChain));
    }

    private void seedNewsAndEvents() {
        if (this.newsRepository.count() == 0) {
            News n1 = new News(
                    "Green Packaging Transition Across Consumer Lines",
                    "Sustainability",
                    "Aegis Consolidated Industries announced a phased shift to 100% recyclable FSC-certified cartons across FreshHome Care and PureHarvest Foods packaging lines, reducing annual virgin plastic usage by an estimated 38% across distribution centers.",
                    "Corporate Communications Desk",
                    true);
            News n2 = new News(
                    "Automated Analytical Quality Lab Commissioned in Gazipur",
                    "Healthcare",
                    "Our Gazipur pharmaceutical quality assurance facility completed full validation trials with expanded HPLC and microbiological testing capacity, accelerating batch release timelines for VitaPure Pharma and MediCare Diagnostics products.",
                    "Nusrat Jahan",
                    true);
            News n3 = new News(
                    "Digital Soil Advisory Service Reaches 5,000 Partner Farms",
                    "Agribusiness",
                    "The AgroYield agronomy extension team expanded localized crop-calendar and micronutrient alerts to 5,000 partner growers across Rajshahi, Bogura, and Rangpur ahead of the upcoming planting cycle.",
                    "Agri Advisory Desk",
                    true);
            News n4 = new News(
                    "Nationwide Cold-Chain Fleet Expansion Completed",
                    "Logistics",
                    "MetroMart Express and Supply Chain Operations commissioned 24 temperature-monitored delivery vehicles connecting Dhaka, Chattogram, and Sylhet hubs to ensure unbroken freshness for perishables and healthcare supplies.",
                    "Operations Desk",
                    true);
            News n5 = new News(
                    "Annual Sustainability & ESG Impact Report Draft",
                    "Corporate",
                    "Draft executive summary outlining carbon reduction milestones, water stewardship investments at Gazipur, and smallholder farmer income gains for the upcoming stakeholder briefing.",
                    "Nusrat Jahan",
                    false);
            this.newsRepository.saveAll(List.of(n1, n2, n3, n4, n5));
        }

        if (this.eventRepository.count() == 0) {
            Event e1 = new Event(
                    "Annual Healthcare & Consumer Innovation Summit 2027",
                    "International Convention City Bashundhara, Dhaka",
                    "Flagship corporate showcase uniting healthcare specialists, retail partners, and supply-chain leaders to preview upcoming VitaPure formulations, home diagnostic tools, and eco-certified household lines.",
                    LocalDate.now().plusDays(25),
                    true);
            Event e2 = new Event(
                    "National Agri-Tech & Hybrid Crop Field Symposium",
                    "Bogura Agronomy Research Station",
                    "Full-day field exhibition demonstrating drought-tolerant paddy trials, precision irrigation scheduling, and on-site soil health diagnostics with AgroYield agronomists.",
                    LocalDate.now().plusDays(45),
                    true);
            Event e3 = new Event(
                    "Gazipur Quality & GMP Compliance Open House",
                    "Gazipur Manufacturing Complex",
                    "Guided facility walkthrough for institutional buyers and quality auditors covering automated analytical laboratories, sterile packaging workflows, and batch traceability standards.",
                    LocalDate.now().plusDays(60),
                    true);
            Event e4 = new Event(
                    "Cold-Chain Retail Logistics Forum Chattogram",
                    "Radisson Blu Bay View, Chattogram",
                    "Regional partner roundtable focused on port-to-shelf cold-chain reliability, inventory forecasting, and MetroMart Express hub expansion across coastal districts.",
                    LocalDate.now().plusDays(75),
                    true);
            Event e5 = new Event(
                    "Internal Supply Chain Efficiency Workshop",
                    "Dhaka Corporate HQ",
                    "Quarterly operational alignment session for warehouse managers and regional distribution leads.",
                    LocalDate.now().plusDays(15),
                    false);
            this.eventRepository.saveAll(List.of(e1, e2, e3, e4, e5));
        }
    }
}
