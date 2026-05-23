angular.module('app')
  .component('etlJobListComponent', {
    templateUrl: 'app/modules/etl/etl-job-list.template.html',
    controller: function($state, EtlApiService) {
      var ctrl = this;
      ctrl.jobs = [];
      ctrl.loading = true;
      ctrl.$onInit = function() {
        EtlApiService.listJobs().then(function(data) {
          ctrl.jobs = data.content || data || [];
        }).catch(function() {
          ctrl.jobs = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.executeJob = function(jobId) {
        if (confirm('Execute this ETL job?')) {
          EtlApiService.executeJob(jobId).then(function() {
            alert('Job execution started.');
          }).catch(function(err) {
            alert((err.data && err.data.message) || 'Failed to execute job.');
          });
        }
      };
      ctrl.getStatusClass = function(active) {
        return active !== false ? 'bg-success' : 'bg-secondary';
      };
    }
  });
