package com.example.platform.shared.config;

import com.example.platform.modules.accesscontrol.domain.entities.AccessRule;
import com.example.platform.modules.accesscontrol.domain.entities.Permission;
import com.example.platform.modules.accesscontrol.domain.entities.PlatformModule;
import com.example.platform.modules.accesscontrol.domain.entities.Role;
import com.example.platform.modules.accesscontrol.domain.repositories.AccessRuleRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.PermissionRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.PlatformModuleRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.RoleRepository;
import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.domain.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PlatformModuleRepository moduleRepository;
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final AccessRuleRepository accessRuleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties adminProperties;

    public DataInitializer(PlatformModuleRepository moduleRepository,
                           PermissionRepository permissionRepository,
                           RoleRepository roleRepository,
                           AccessRuleRepository accessRuleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AdminProperties adminProperties) {
        this.moduleRepository = moduleRepository;
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
        this.accessRuleRepository = accessRuleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminProperties = adminProperties;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (moduleRepository.count() > 0) {
            return;
        }
        List<Role> roles = createRoles();
        List<PlatformModule> modules = createModules();
        List<Permission> permissions = createPermissions();
        createAccessRules();
        createAdminUser(modules, permissions, roles);
    }

    private List<PlatformModule> createModules() {
        List<PlatformModule> modules = List.of(
            createModule("IDENTITY", "Identity and Access Management", "User identity and authentication management"),
            createModule("ACCESS_CONTROL", "Access Control", "Role and permission management"),
            createModule("SCHEDULING", "Scheduling", "Appointment and resource scheduling"),
            createModule("ECOMMERCE", "E-Commerce", "Product, cart, order and payment management"),
            createModule("MANAGEMENT", "Management", "Dashboards, reports and operational APIs"),
            createModule("ETL", "ETL", "Extract, transform and load pipelines")
        );
        moduleRepository.saveAll(modules);
        log.info("Created {} platform modules", modules.size());
        return modules;
    }

    private PlatformModule createModule(String code, String name, String description) {
        PlatformModule m = new PlatformModule();
        m.setId(UUID.randomUUID());
        m.setCode(code);
        m.setName(name);
        m.setDescription(description);
        m.setEnabled(true);
        m.setCreatedAt(LocalDateTime.now());
        m.setUpdatedAt(LocalDateTime.now());
        return m;
    }

    private List<Role> createRoles() {
        List<Role> roles = new ArrayList<>();
        for (String[] roleData : new String[][]{
            {"ADMIN", "Administrator", "Full system access"},
            {"MANAGER", "Manager", "Management access"},
            {"CUSTOMER", "Customer", "E-commerce customer access"},
            {"OPERATOR", "Operator", "General operations"},
            {"ETL_OPERATOR", "ETL Operator", "ETL pipeline operations"},
            {"SCHEDULE_MANAGER", "Schedule Manager", "Schedule management"},
            {"CATALOG_MANAGER", "Catalog Manager", "Product catalog management"},
            {"ORDER_MANAGER", "Order Manager", "Order management"}
        }) {
            Role r = new Role();
            r.setCode(roleData[0]);
            r.setName(roleData[1]);
            r.setDescription(roleData[2]);
            r.setEnabled(true);
            roles.add(r);
        }
        roleRepository.saveAll(roles);
        log.info("Created {} roles", roles.size());
        return roles;
    }

    private List<Permission> createPermissions() {
        List<Permission> permissions = new ArrayList<>();
        for (String[] permData : new String[][]{
            {"USER_CREATE", "Create User", "Create new user accounts", "IDENTITY"},
            {"USER_READ", "Read User", "View user details", "IDENTITY"},
            {"USER_UPDATE", "Update User", "Update user information", "IDENTITY"},
            {"USER_DISABLE", "Disable User", "Disable user accounts", "IDENTITY"},
            {"USER_ASSIGN_PERMISSION", "Assign Permission", "Assign permissions to users", "IDENTITY"},
            {"MODULE_CREATE", "Create Module", "Create new platform modules", "ACCESS_CONTROL"},
            {"MODULE_READ", "Read Module", "View module details", "ACCESS_CONTROL"},
            {"MODULE_UPDATE", "Update Module", "Update module configuration", "ACCESS_CONTROL"},
            {"MODULE_DELETE", "Delete Module", "Delete platform modules", "ACCESS_CONTROL"},
            {"MODULE_ENABLE", "Enable Module", "Enable platform modules", "ACCESS_CONTROL"},
            {"MODULE_DISABLE", "Disable Module", "Disable platform modules", "ACCESS_CONTROL"},
            {"MODULE_MANAGE", "Manage Module", "Manage all module operations", "ACCESS_CONTROL"},
            {"PERMISSION_CREATE", "Create Permission", "Create new permissions", "ACCESS_CONTROL"},
            {"PERMISSION_READ", "Read Permission", "View permission details", "ACCESS_CONTROL"},
            {"PERMISSION_UPDATE", "Update Permission", "Update permission details", "ACCESS_CONTROL"},
            {"PERMISSION_DELETE", "Delete Permission", "Delete permissions", "ACCESS_CONTROL"},
            {"PERMISSION_ENABLE", "Enable Permission", "Enable permissions", "ACCESS_CONTROL"},
            {"PERMISSION_DISABLE", "Disable Permission", "Disable permissions", "ACCESS_CONTROL"},
            {"PERMISSION_MANAGE", "Manage Permission", "Manage all permission operations", "ACCESS_CONTROL"},
            {"ACCESS_RULE_CREATE", "Create Access Rule", "Create new access rules", "ACCESS_CONTROL"},
            {"ACCESS_RULE_READ", "Read Access Rule", "View access rules", "ACCESS_CONTROL"},
            {"ACCESS_RULE_UPDATE", "Update Access Rule", "Update access rules", "ACCESS_CONTROL"},
            {"ACCESS_RULE_DELETE", "Delete Access Rule", "Delete access rules", "ACCESS_CONTROL"},
            {"ACCESS_RULE_ENABLE", "Enable Access Rule", "Enable access rules", "ACCESS_CONTROL"},
            {"ACCESS_RULE_DISABLE", "Disable Access Rule", "Disable access rules", "ACCESS_CONTROL"},
            {"ACCESS_RULE_MANAGE", "Manage Access Rule", "Manage all access rule operations", "ACCESS_CONTROL"},
            {"SCHEDULE_CREATE", "Create Schedule", "Create new schedules", "SCHEDULING"},
            {"SCHEDULE_READ", "Read Schedule", "View schedule details", "SCHEDULING"},
            {"SCHEDULE_UPDATE", "Update Schedule", "Update schedules", "SCHEDULING"},
            {"SCHEDULE_CANCEL", "Cancel Schedule", "Cancel schedules", "SCHEDULING"},
            {"SCHEDULE_MANAGE_QUEUE", "Manage Queue", "Manage waiting queues", "SCHEDULING"},
            {"SCHEDULE_VIEW_REALTIME", "View Realtime", "View real-time schedule updates", "SCHEDULING"},
            {"PRODUCT_CREATE", "Create Product", "Create new products", "ECOMMERCE"},
            {"PRODUCT_READ", "Read Product", "View product details", "ECOMMERCE"},
            {"PRODUCT_UPDATE", "Update Product", "Update products", "ECOMMERCE"},
            {"PRODUCT_DELETE", "Delete Product", "Delete products", "ECOMMERCE"},
            {"CATEGORY_MANAGE", "Manage Category", "Manage product categories", "ECOMMERCE"},
            {"ORDER_CREATE", "Create Order", "Create new orders", "ECOMMERCE"},
            {"ORDER_READ", "Read Order", "View order details", "ECOMMERCE"},
            {"ORDER_CANCEL", "Cancel Order", "Cancel orders", "ECOMMERCE"},
            {"ORDER_MANAGE", "Manage Order", "Manage all orders", "ECOMMERCE"},
            {"PAYMENT_PROCESS", "Process Payment", "Process payments", "ECOMMERCE"},
            {"PAYMENT_READ", "Read Payment", "View payment details", "ECOMMERCE"},
            {"MANAGEMENT_READ", "Read Management", "View management data", "MANAGEMENT"},
            {"MANAGEMENT_WRITE", "Write Management", "Create management data", "MANAGEMENT"},
            {"ETL_JOB_CREATE", "Create ETL Job", "Create ETL job definitions", "ETL"},
            {"ETL_JOB_READ", "Read ETL Job", "View ETL job details", "ETL"},
            {"ETL_JOB_RUN", "Run ETL Job", "Execute ETL jobs", "ETL"},
            {"ETL_JOB_CANCEL", "Cancel ETL Job", "Cancel running ETL jobs", "ETL"},
            {"ETL_JOB_MANAGE", "Manage ETL Job", "Manage all ETL operations", "ETL"}
        }) {
            Permission p = new Permission();
            p.setId(UUID.randomUUID());
            p.setCode(permData[0]);
            p.setName(permData[1]);
            p.setDescription(permData[2]);
            p.setModuleCode(permData[3]);
            p.setEnabled(true);
            p.setCreatedAt(LocalDateTime.now());
            p.setUpdatedAt(LocalDateTime.now());
            permissions.add(p);
        }
        permissionRepository.saveAll(permissions);
        log.info("Created {} permissions", permissions.size());
        return permissions;
    }

    private void createAccessRules() {
        List<AccessRule> rules = new ArrayList<>();
        rules.add(createRule("IDENTITY", "/api/admin/users/**", "CREATE", "USER_CREATE"));
        rules.add(createRule("IDENTITY", "/api/admin/users/**", "READ", "USER_READ"));
        rules.add(createRule("IDENTITY", "/api/admin/users/**", "UPDATE", "USER_UPDATE"));
        rules.add(createRule("IDENTITY", "/api/admin/users/**", "DELETE", "USER_DISABLE"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/modules/**", "CREATE", "MODULE_CREATE"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/modules/**", "READ", "MODULE_READ"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/modules/**", "UPDATE", "MODULE_UPDATE"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/modules/**", "DELETE", "MODULE_DELETE"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/permissions/**", "CREATE", "PERMISSION_CREATE"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/permissions/**", "READ", "PERMISSION_READ"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/permissions/**", "UPDATE", "PERMISSION_UPDATE"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/permissions/**", "DELETE", "PERMISSION_DELETE"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/access-rules/**", "CREATE", "ACCESS_RULE_CREATE"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/access-rules/**", "READ", "ACCESS_RULE_READ"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/access-rules/**", "UPDATE", "ACCESS_RULE_UPDATE"));
        rules.add(createRule("ACCESS_CONTROL", "/api/admin/access-rules/**", "DELETE", "ACCESS_RULE_DELETE"));
        rules.add(createRule("SCHEDULING", "/api/schedules/**", "CREATE", "SCHEDULE_CREATE"));
        rules.add(createRule("SCHEDULING", "/api/schedules/**", "READ", "SCHEDULE_READ"));
        rules.add(createRule("SCHEDULING", "/api/schedules/**", "UPDATE", "SCHEDULE_UPDATE"));
        rules.add(createRule("SCHEDULING", "/api/schedules/**", "CANCEL", "SCHEDULE_CANCEL"));
        rules.add(createRule("ECOMMERCE", "/api/products/**", "CREATE", "PRODUCT_CREATE"));
        rules.add(createRule("ECOMMERCE", "/api/products/**", "READ", "PRODUCT_READ"));
        rules.add(createRule("ECOMMERCE", "/api/products/**", "UPDATE", "PRODUCT_UPDATE"));
        rules.add(createRule("ECOMMERCE", "/api/products/**", "DELETE", "PRODUCT_DELETE"));
        rules.add(createRule("ECOMMERCE", "/api/orders/**", "CREATE", "ORDER_CREATE"));
        rules.add(createRule("ECOMMERCE", "/api/orders/**", "READ", "ORDER_READ"));
        rules.add(createRule("ECOMMERCE", "/api/orders/**", "CANCEL", "ORDER_CANCEL"));
        rules.add(createRule("ETL", "/api/etl/jobs/**", "RUN", "ETL_JOB_RUN"));
        accessRuleRepository.saveAll(rules);
        log.info("Created {} access rules", rules.size());
    }

    private AccessRule createRule(String moduleCode, String resource, String action, String requiredPermission) {
        AccessRule r = new AccessRule();
        r.setId(UUID.randomUUID());
        r.setModuleCode(moduleCode);
        r.setResource(resource);
        r.setAction(action);
        r.setRequiredPermission(requiredPermission);
        r.setEnabled(true);
        r.setCreatedAt(LocalDateTime.now());
        r.setUpdatedAt(LocalDateTime.now());
        return r;
    }

    private void createAdminUser(List<PlatformModule> modules, List<Permission> permissions, List<Role> roles) {
        if (adminProperties.email() == null || adminProperties.email().isBlank()) {
            log.warn("Admin email not configured, skipping admin user creation");
            return;
        }
        if (userRepository.findByEmail(adminProperties.email()).isPresent()) {
            return;
        }
        User adminUser = User.builder()
            .id(UUID.randomUUID())
            .name(adminProperties.name())
            .email(adminProperties.email())
            .passwordHash(passwordEncoder.encode(adminProperties.password()))
            .enabled(true)
            .roles(roles.stream().map(Role::getCode).collect(Collectors.toSet()))
            .modules(modules.stream().map(PlatformModule::getCode).collect(Collectors.toSet()))
            .permissions(permissions.stream().map(Permission::getCode).collect(Collectors.toSet()))
            .build();
        userRepository.save(adminUser);
        log.info("Created admin user with {} modules and {} permissions", modules.size(), permissions.size());
    }
}
