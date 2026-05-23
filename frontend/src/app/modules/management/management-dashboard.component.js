angular.module('app')
  .component('managementDashboardComponent', {
    templateUrl: 'app/modules/management/management-dashboard.template.html',
    controller: function(ManagementApiService) {
      var ctrl = this;
      ctrl.metrics = {};
      ctrl.loading = true;
      ctrl.$onInit = function() {
        ManagementApiService.getDashboardMetrics().then(function(data) {
          ctrl.metrics = data;
        }).catch(function() {
          ctrl.metrics = { totalUsers: 0, totalOrders: 0, totalSchedules: 0, activeModules: 0, totalEtlJobs: 0, totalExecutions: 0 };
        }).finally(function() {
          ctrl.loading = false;
        });
      };
    }
  });
