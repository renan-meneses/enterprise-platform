angular.module('app')
  .component('etlExecutionListComponent', {
    templateUrl: 'app/modules/etl/etl-execution-list.template.html',
    controller: function(EtlApiService) {
      var ctrl = this;
      ctrl.executions = [];
      ctrl.loading = true;
      ctrl.page = 0;
      ctrl.totalPages = 0;
      ctrl.loadExecutions = function() {
        ctrl.loading = true;
        EtlApiService.listExecutions({ page: ctrl.page, size: 15 }).then(function(data) {
          ctrl.executions = data.content || data || [];
          ctrl.totalPages = data.totalPages || 1;
        }).catch(function() {
          ctrl.executions = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.$onInit = function() {
        ctrl.loadExecutions();
      };
      ctrl.getStatusClass = function(status) {
        var map = { COMPLETED: 'badge-completed', RUNNING: 'badge-processing', FAILED: 'badge-cancelled', PENDING: 'badge-pending' };
        return map[status] || 'bg-secondary';
      };
      ctrl.goToPage = function(page) {
        if (page >= 0 && page < ctrl.totalPages) {
          ctrl.page = page;
          ctrl.loadExecutions();
        }
      };
      ctrl.getPages = function() {
        var pages = [];
        for (var i = 0; i < ctrl.totalPages; i++) pages.push(i);
        return pages;
      };
    }
  });
