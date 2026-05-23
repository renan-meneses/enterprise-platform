angular.module('app')
  .config(function($stateProvider) {
    $stateProvider
      .state('main', {
        url: '',
        abstract: true,
        component: 'mainLayoutComponent'
      })
      .state('login', {
        url: '/login',
        component: 'loginComponent'
      })
      .state('register', {
        url: '/register',
        component: 'registerComponent'
      })
      .state('oauth2-callback', {
        url: '/oauth2/callback?token&refreshToken&tokenType',
        component: 'oauth2CallbackComponent'
      })
      .state('dashboard', {
        url: '/dashboard',
        component: 'dashboardComponent',
        parent: 'main'
      })
      .state('admin.users', {
        url: '/admin/users',
        component: 'userListComponent',
        parent: 'main'
      })
      .state('admin.users.create', {
        url: '/admin/users/create',
        component: 'userFormComponent',
        parent: 'main'
      })
      .state('admin.users.edit', {
        url: '/admin/users/:id/edit',
        component: 'userEditComponent',
        parent: 'main'
      })
      .state('admin.modules', {
        url: '/admin/modules',
        component: 'moduleListComponent',
        parent: 'main'
      })
      .state('admin.modules.create', {
        url: '/admin/modules/create',
        component: 'moduleFormComponent',
        parent: 'main'
      })
      .state('admin.modules.edit', {
        url: '/admin/modules/:id/edit',
        component: 'moduleEditComponent',
        parent: 'main'
      })
      .state('admin.permissions', {
        url: '/admin/permissions',
        component: 'permissionListComponent',
        parent: 'main'
      })
      .state('admin.permissions.create', {
        url: '/admin/permissions/create',
        component: 'permissionFormComponent',
        parent: 'main'
      })
      .state('admin.permissions.edit', {
        url: '/admin/permissions/:id/edit',
        component: 'permissionEditComponent',
        parent: 'main'
      })
      .state('admin.access-rules', {
        url: '/admin/access-rules',
        component: 'accessRuleListComponent',
        parent: 'main'
      })
      .state('admin.access-rules.create', {
        url: '/admin/access-rules/create',
        component: 'accessRuleFormComponent',
        parent: 'main'
      })
      .state('admin.access-rules.edit', {
        url: '/admin/access-rules/:id/edit',
        component: 'accessRuleEditComponent',
        parent: 'main'
      })
      .state('scheduling.calendar', {
        url: '/scheduling/calendar',
        component: 'schedulingCalendarComponent',
        parent: 'main'
      })
      .state('scheduling.appointments', {
        url: '/scheduling/appointments',
        component: 'appointmentListComponent',
        parent: 'main'
      })
      .state('scheduling.appointments.create', {
        url: '/scheduling/appointments/create',
        component: 'appointmentFormComponent',
        parent: 'main'
      })
      .state('scheduling.appointments.edit', {
        url: '/scheduling/appointments/:id/edit',
        component: 'appointmentFormComponent',
        parent: 'main'
      })
      .state('scheduling.queue', {
        url: '/scheduling/queue',
        component: 'waitingQueueComponent',
        parent: 'main'
      })
      .state('ecommerce.products', {
        url: '/ecommerce/products',
        component: 'productListComponent',
        parent: 'main'
      })
      .state('ecommerce.products.create', {
        url: '/ecommerce/products/create',
        component: 'productFormComponent',
        parent: 'main'
      })
      .state('ecommerce.products.edit', {
        url: '/ecommerce/products/:id/edit',
        component: 'productFormComponent',
        parent: 'main'
      })
      .state('ecommerce.cart', {
        url: '/ecommerce/cart',
        component: 'cartComponent',
        parent: 'main'
      })
      .state('ecommerce.orders', {
        url: '/ecommerce/orders',
        component: 'orderListComponent',
        parent: 'main'
      })
      .state('ecommerce.orders.detail', {
        url: '/ecommerce/orders/:id',
        component: 'orderDetailComponent',
        parent: 'main'
      })
      .state('ecommerce.payments', {
        url: '/ecommerce/payments',
        component: 'orderListComponent',
        parent: 'main'
      })
      .state('management.dashboard', {
        url: '/management/dashboard',
        component: 'managementDashboardComponent',
        parent: 'main'
      })
      .state('management.audit-logs', {
        url: '/management/audit-logs',
        component: 'auditLogListComponent',
        parent: 'main'
      })
      .state('etl.jobs', {
        url: '/etl/jobs',
        component: 'etlJobListComponent',
        parent: 'main'
      })
      .state('etl.jobs.detail', {
        url: '/etl/jobs/:id',
        component: 'etlJobDetailComponent',
        parent: 'main'
      })
      .state('etl.executions', {
        url: '/etl/executions',
        component: 'etlExecutionListComponent',
        parent: 'main'
      })
      .state('unauthorized', {
        url: '/unauthorized',
        component: 'unauthorizedComponent'
      })
      .state('not-found', {
        url: '/not-found',
        component: 'notFoundComponent'
      });
  });
