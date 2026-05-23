angular.module('app')
  .component('dashboardComponent', {
    templateUrl: 'app/modules/dashboard/dashboard.template.html',
    controller: function(ManagementApiService, SchedulingApiService, EcommerceApiService) {
      var ctrl = this;
      ctrl.stats = {};
      ctrl.recentActivity = [];
      ctrl.loading = true;
      ctrl.$onInit = function() {
        ManagementApiService.getDashboardMetrics().then(function(data) {
          ctrl.stats = data;
        }).catch(function() {
          ctrl.stats = { totalUsers: 0, activeModules: 0, totalOrders: 0, totalSchedules: 0 };
        });
        ManagementApiService.getAuditLogs({ page: 0, size: 5 }).then(function(data) {
          ctrl.recentActivity = data.content || data || [];
        }).catch(function() {
          ctrl.recentActivity = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
    }
  });
