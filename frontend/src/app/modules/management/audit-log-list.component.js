angular.module('app')
  .component('auditLogListComponent', {
    templateUrl: 'app/modules/management/audit-log-list.template.html',
    controller: function(ManagementApiService) {
      var ctrl = this;
      ctrl.logs = [];
      ctrl.loading = true;
      ctrl.page = 0;
      ctrl.totalPages = 0;
      ctrl.loadLogs = function() {
        ctrl.loading = true;
        ManagementApiService.getAuditLogs({ page: ctrl.page, size: 15 }).then(function(data) {
          ctrl.logs = data.content || data || [];
          ctrl.totalPages = data.totalPages || 1;
        }).catch(function() {
          ctrl.logs = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.$onInit = function() {
        ctrl.loadLogs();
      };
      ctrl.goToPage = function(page) {
        if (page >= 0 && page < ctrl.totalPages) {
          ctrl.page = page;
          ctrl.loadLogs();
        }
      };
      ctrl.getPages = function() {
        var pages = [];
        for (var i = 0; i < ctrl.totalPages; i++) pages.push(i);
        return pages;
      };
    }
  });
