angular.module('app')
  .service('ManagementApiService', function(ApiClient) {
    this.getDashboardMetrics = function() {
      return ApiClient.get('/api/management/dashboard');
    };
    this.getAuditLogs = function(params) {
      return ApiClient.get('/api/management/audit-logs', params);
    };
  });
