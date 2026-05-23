angular.module('app')
  .service('ModuleApiService', function(ApiClient) {
    this.list = function(params) {
      return ApiClient.get('/api/modules', params);
    };
    this.get = function(id) {
      return ApiClient.get('/api/modules/' + id);
    };
    this.create = function(module) {
      return ApiClient.post('/api/modules', module);
    };
    this.update = function(id, module) {
      return ApiClient.put('/api/modules/' + id, module);
    };
    this.delete = function(id) {
      return ApiClient.delete('/api/modules/' + id);
    };
  });
