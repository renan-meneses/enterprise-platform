angular.module('app')
  .component('etlJobDetailComponent', {
    templateUrl: 'app/modules/etl/etl-job-detail.template.html',
    controller: function($state, $stateParams, EtlApiService) {
      var ctrl = this;
      ctrl.job = {};
      ctrl.executions = [];
      ctrl.loading = true;
      ctrl.$onInit = function() {
        EtlApiService.getJob($stateParams.id).then(function(data) {
          ctrl.job = data;
        });
        EtlApiService.listExecutions({ jobId: $stateParams.id, page: 0, size: 10 }).then(function(data) {
          ctrl.executions = data.content || data || [];
        }).catch(function() {
          ctrl.executions = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.executeJob = function() {
        if (confirm('Execute this ETL job?')) {
          EtlApiService.executeJob($stateParams.id).then(function() {
            alert('Job execution started.');
            EtlApiService.listExecutions({ jobId: $stateParams.id, page: 0, size: 10 }).then(function(data) {
              ctrl.executions = data.content || data || [];
            });
          });
        }
      };
      ctrl.getStatusClass = function(status) {
        var map = { COMPLETED: 'badge-completed', RUNNING: 'badge-processing', FAILED: 'badge-cancelled', PENDING: 'badge-pending' };
        return map[status] || 'bg-secondary';
      };
    }
  });
