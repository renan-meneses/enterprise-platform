angular.module('app')
  .service('EtlApiService', function(ApiClient) {
    this.listJobs = function(params) {
      return ApiClient.get('/api/etl/jobs', params);
    };
    this.getJob = function(id) {
      return ApiClient.get('/api/etl/jobs/' + id);
    };
    this.createJob = function(job) {
      return ApiClient.post('/api/etl/jobs', job);
    };
    this.updateJob = function(id, job) {
      return ApiClient.put('/api/etl/jobs/' + id, job);
    };
    this.deleteJob = function(id) {
      return ApiClient.delete('/api/etl/jobs/' + id);
    };
    this.executeJob = function(id) {
      return ApiClient.post('/api/etl/jobs/' + id + '/execute', {});
    };
    this.listExecutions = function(params) {
      return ApiClient.get('/api/etl/executions', params);
    };
    this.getExecution = function(id) {
      return ApiClient.get('/api/etl/executions/' + id);
    };
  });
