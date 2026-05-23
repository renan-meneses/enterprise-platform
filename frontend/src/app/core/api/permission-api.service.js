angular.module('app')
  .service('PermissionApiService', function(ApiClient) {
    this.list = function(params) {
      return ApiClient.get('/api/permissions', params);
    };
    this.get = function(id) {
      return ApiClient.get('/api/permissions/' + id);
    };
    this.create = function(permission) {
      return ApiClient.post('/api/permissions', permission);
    };
    this.update = function(id, permission) {
      return ApiClient.put('/api/permissions/' + id, permission);
    };
    this.delete = function(id) {
      return ApiClient.delete('/api/permissions/' + id);
    };
  });
