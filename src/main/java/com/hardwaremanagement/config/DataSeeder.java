package com.hardwaremanagement.config;

import com.hardwaremanagement.model.*;
import com.hardwaremanagement.model.enums.InventoryItemType;
import com.hardwaremanagement.model.enums.Role;
import com.hardwaremanagement.model.enums.SalaryType;
import com.hardwaremanagement.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class DataSeeder implements CommandLineRunner {

        private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

        private final UserRepository userRepository;
        private final CategoryRepository categoryRepository;
        private final SupplierRepository supplierRepository;
        private final ProductRepository productRepository;
        private final EmployeeRepository employeeRepository;
        private final PasswordEncoder passwordEncoder;

        public DataSeeder(UserRepository userRepository, CategoryRepository categoryRepository,
                        SupplierRepository supplierRepository, ProductRepository productRepository,
                        EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
                this.userRepository = userRepository;
                this.categoryRepository = categoryRepository;
                this.supplierRepository = supplierRepository;
                this.productRepository = productRepository;
                this.employeeRepository = employeeRepository;
                this.passwordEncoder = passwordEncoder;
        }

        @Override
        public void run(String... args) {
                log.info("Checking database for seeding...");

                // Users
                if (userRepository.count() == 0) {
                        log.info("Seeding users...");
                        User admin = User.builder()
                                        .username("admin")
                                        .password(passwordEncoder.encode("admin123"))
                                        .email("pamidurashmitha@gmail.com")
                                        .role(Role.ADMIN)
                                        .active(true)
                                        .build();
                        userRepository.save(admin);

                        User staff = User.builder()
                                        .username("staff")
                                        .password(passwordEncoder.encode("staff123"))
                                        .email("staff@hardware.com")
                                        .role(Role.STAFF)
                                        .active(true)
                                        .build();
                        userRepository.save(staff);
                }

                // Categories
                Category plumbing = categoryRepository.findByNameIgnoreCase("Plumbing").orElse(null);
                Category electrical = categoryRepository.findByNameIgnoreCase("Electrical").orElse(null);
                Category paint = categoryRepository.findByNameIgnoreCase("Paint").orElse(null);
                Category tools = categoryRepository.findByNameIgnoreCase("Tools").orElse(null);
                Category masonry = categoryRepository.findByNameIgnoreCase("Cement & Masonry").orElse(null);
                Category roofing = categoryRepository.findByNameIgnoreCase("Roofing").orElse(null);

                if (categoryRepository.count() == 0) {
                        log.info("Seeding categories...");
                        plumbing = categoryRepository.save(Category.builder().name("Plumbing").build());
                        electrical = categoryRepository.save(Category.builder().name("Electrical").build());
                        paint = categoryRepository.save(Category.builder().name("Paint").build());
                        tools = categoryRepository.save(Category.builder().name("Tools").build());
                        masonry = categoryRepository.save(Category.builder().name("Cement & Masonry").build());
                        roofing = categoryRepository.save(Category.builder().name("Roofing").build());
                }

                // Suppliers
                Supplier buildmart = null;
                Supplier protool = null;
                if (supplierRepository.count() == 0) {
                        log.info("Seeding suppliers...");
                        buildmart = Supplier.builder()
                                        .name("BuildMart Supplies")
                                        .contactPerson("Kamal Perera")
                                        .phone("+94 77 123 4567")
                                        .email("info@buildmart.lk")
                                        .address("No. 45, Galle Road, Colombo 03")
                                        .active(true)
                                        .build();
                        buildmart = supplierRepository.save(buildmart);

                        protool = Supplier.builder()
                                        .name("ProTool Imports")
                                        .contactPerson("Nimal Fernando")
                                        .phone("+94 77 987 6543")
                                        .email("sales@protool.lk")
                                        .address("No. 12, Industrial Zone, Kaduwela")
                                        .active(true)
                                        .build();
                        protool = supplierRepository.save(protool);
                }

                // Products
                if (productRepository.count() == 0 && plumbing != null && electrical != null && paint != null
                                && tools != null && masonry != null && roofing != null
                                && buildmart != null && protool != null) {
                        log.info("Seeding products...");
                        // Plumbing (3)
                        createProduct("Copper Wire", plumbing, "High-quality copper wire for plumbing",
                                        "Aisle A, Shelf 1",
                                        50, 10, new BigDecimal("350.00"), new BigDecimal("25"), buildmart, "CW001", null, null, null);
                        createProduct("PVC Pipe 1 inch", plumbing, "Durable PVC pipe 1 inch diameter",
                                        "Aisle A, Shelf 2",
                                        100, 20, new BigDecimal("120.00"), new BigDecimal("30"), buildmart, "PP002",
                                        "/images/products/pvc-pipe-1inch.jpg", null, null);
                        createProduct("Brass Ball Valve 1 inch", plumbing,
                                        "Heavy-duty forged brass ball valve with quarter-turn lever handle for water supply lines.",
                                        "Aisle A, Shelf 3",
                                        60, 12, new BigDecimal("650.00"), new BigDecimal("30"), buildmart, "BV003",
                                        "/images/products/brass-ball-valve.svg", "AquaFlow", "1 inch");

                        // Electrical (3)
                        createProduct("LED Bulb 9W", electrical, "Energy-saving LED bulb 9W", "Aisle B, Shelf 1",
                                        200, 30, new BigDecimal("250.00"), new BigDecimal("40"), protool, "LB001",
                                        "/images/products/led-bulb-9w.jpg", null, null);
                        createProduct("Heavy Duty Extension Cord 5m", electrical,
                                        "5-meter 13A heavy-duty extension cord with 4-way surge-protected power strip.",
                                        "Aisle B, Shelf 2",
                                        35, 8, new BigDecimal("1400.00"), new BigDecimal("25"), protool, "EC002",
                                        "/images/products/extension-cord-5m.svg", "VoltMax", "5 Meters / 13A");
                        createProduct("Double Wall Socket 13A", electrical,
                                        "Twin 13A switched wall electrical socket faceplate with flame-retardant housing.",
                                        "Aisle B, Shelf 3",
                                        80, 15, new BigDecimal("420.00"), new BigDecimal("35"), protool, "WS003",
                                        "/images/products/double-wall-socket.svg", "VoltMax", "13A Twin");

                        // Paint (3)
                        createProduct("Emulsion Paint White 4L", paint, "Premium white emulsion paint 4 liters",
                                        "Aisle C, Shelf 1",
                                        30, 5, new BigDecimal("1800.00"), new BigDecimal("20"), buildmart, "EPW001",
                                        "/images/products/emulsion-paint-white-4l.jpg", null, null);
                        createProduct("Paint Roller & Tray Set 9 inch", paint,
                                        "Complete 9-inch microfiber paint roller frame and deep-well plastic paint tray set.",
                                        "Aisle C, Shelf 2",
                                        40, 10, new BigDecimal("580.00"), new BigDecimal("30"), buildmart, "PR002",
                                        "/images/products/paint-roller-set.svg", "ColorPro", "9 inch");
                        createProduct("Wood Primer Paint 1L", paint,
                                        "Fast-drying alkyd wood primer for interior and exterior timber preparation.",
                                        "Aisle C, Shelf 3",
                                        25, 6, new BigDecimal("950.00"), new BigDecimal("25"), buildmart, "WP003",
                                        "/images/products/wood-primer-1l.svg", "ColorPro", "1 Liter");

                        // Tools (3)
                        createProduct("Claw Hammer 16oz", tools, "Steel claw hammer with rubber grip",
                                        "Aisle D, Shelf 1",
                                        45, 8, new BigDecimal("750.00"), new BigDecimal("35"), protool, "CH001",
                                        "/images/products/claw-hammer-16oz.jpg", null, null);
                        createProduct("Cordless Drill Driver 18V", tools,
                                        "Compact 18V lithium-ion cordless drill driver with 2-speed gearbox and keyless chuck.",
                                        "Aisle D, Shelf 2",
                                        15, 4, new BigDecimal("12500.00"), new BigDecimal("20"), protool, "CD002",
                                        "/images/products/cordless-drill-18v.svg", "ProTool", "18V Li-Ion");
                        createProduct("Adjustable Wrench 10 inch", tools,
                                        "Chrome vanadium steel adjustable spanner with precision-machined jaws and metric scale.",
                                        "Aisle D, Shelf 3",
                                        50, 10, new BigDecimal("880.00"), new BigDecimal("30"), protool, "AW003",
                                        "/images/products/adjustable-wrench-10inch.svg", "ProTool", "10 inch (250mm)");

                        // Cement & Masonry (3)
                        createProduct("Portland Cement 50kg", masonry,
                                        "High-strength ordinary Portland cement 50kg bag suitable for structural concrete and masonry.",
                                        "Aisle E, Bay 1",
                                        120, 25, new BigDecimal("1850.00"), new BigDecimal("15"), buildmart, "PC001",
                                        "/images/products/portland-cement-50kg.svg", "LankaBuild", "50 kg Bag");
                        createProduct("Steel Brick Trowel 11 inch", masonry,
                                        "Tempered carbon steel bricklaying trowel with ergonomic non-slip handle.",
                                        "Aisle E, Shelf 2",
                                        40, 8, new BigDecimal("620.00"), new BigDecimal("30"), protool, "BT002",
                                        "/images/products/brick-trowel-11inch.svg", "ProTool", "11 inch");
                        createProduct("Waterproofing Compound 5L", masonry,
                                        "Integral liquid waterproofing additive for cement mortar, plaster, and concrete slabs.",
                                        "Aisle E, Shelf 3",
                                        20, 5, new BigDecimal("3200.00"), new BigDecimal("25"), buildmart, "WC003",
                                        "/images/products/waterproofing-5l.svg", "LankaBuild", "5 Liters");

                        // Roofing (3)
                        createProduct("Galvanized Roofing Sheet 8ft", roofing,
                                        "Corrosion-resistant corrugated galvanized steel roofing sheet for durable weather protection.",
                                        "Yard F, Rack 1",
                                        75, 15, new BigDecimal("2400.00"), new BigDecimal("20"), buildmart, "RS001",
                                        "/images/products/galvanized-roofing-sheet.svg", "RoofShield", "8 ft x 2.5 ft");
                        createProduct("Asphalt Roof Sealant 4L", roofing,
                                        "Flexible fiber-reinforced bitumen roof sealant for leak repair and flashing protection.",
                                        "Yard F, Shelf 2",
                                        18, 5, new BigDecimal("2100.00"), new BigDecimal("25"), buildmart, "AS002",
                                        "/images/products/roof-sealant-4l.svg", "RoofShield", "4 Liters");
                        createProduct("Galvanized Roofing Nails 3 inch", roofing,
                                        "Umbrella-head galvanized steel roofing nails with EPDM sealing washers.",
                                        "Yard F, Shelf 3",
                                        90, 20, new BigDecimal("450.00"), new BigDecimal("30"), protool, "RN003",
                                        "/images/products/roofing-nails-1kg.svg", "RoofShield", "3 inch (1 kg Pack)");
                }

                // Employees
                if (employeeRepository.count() == 0) {
                        log.info("Seeding employees...");
                        Employee john = Employee.builder()
                                        .fullName("John Silva")
                                        .email("john.silva@hardware.com")
                                        .phone("+94 77 555 1234")
                                        .nic("851234567V")
                                        .salaryType(SalaryType.DAILY)
                                        .baseSalary(new BigDecimal("2500.00"))
                                        .overtimeHourlyRate(new BigDecimal("500.00"))
                                        .active(true)
                                        .build();
                        employeeRepository.save(john);

                        Employee priya = Employee.builder()
                                        .fullName("Priya Mendis")
                                        .email("priya.mendis@hardware.com")
                                        .phone("+94 77 555 5678")
                                        .nic("199212345678")
                                        .salaryType(SalaryType.MONTHLY)
                                        .baseSalary(new BigDecimal("45000.00"))
                                        .active(true)
                                        .build();
                        employeeRepository.save(priya);
                }

                log.info("Database seed check completed!");
        }

        private void createProduct(String name, Category category, String description, String location,
                        int quantity, int reorderLimit, BigDecimal costPrice, BigDecimal profitPercent,
                        Supplier supplier, String productId, String imageUrl, String brand, String size) {
                BigDecimal sellingPrice = costPrice.multiply(
                                BigDecimal.ONE.add(
                                                profitPercent.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)))
                                .setScale(2, RoundingMode.HALF_UP);

                Product product = Product.builder()
                                .productId(productId)
                                .name(name)
                                .category(category)
                                .description(description)
                                .brand(brand)
                                .size(size)
                                .location(location)
                                .quantity(quantity)
                                .reorderLimit(reorderLimit)
                                .costPrice(costPrice)
                                .profitPercent(profitPercent)
                                .sellingPrice(sellingPrice)
                                .imageUrl(imageUrl)
                                .supplier(supplier)
                                .inventoryItemType(InventoryItemType.SUPPLIER_ITEM)
                                .build();
                productRepository.save(product);
        }
}
