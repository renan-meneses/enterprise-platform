angular.module('app')
  .service('UserApiService', function(ApiClient) {
    this.list = function(params) {
      return ApiClient.get('/api/users', params);
    };
    this.get = function(id) {
      return ApiClient.get('/api/users/' + id);
    };
    this.create = function(user) {
      return ApiClient.post('/api/users', user);
    };
    this.update = function(id, user) {
      return ApiClient.put('/api/users/' + id, user);
    };
    this.delete = function(id) {
      return ApiClient.delete('/api/users/' + id);
    };
  });
