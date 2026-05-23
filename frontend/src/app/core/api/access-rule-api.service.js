angular.module('app')
  .service('AccessRuleApiService', function(ApiClient) {
    this.list = function(params) {
      return ApiClient.get('/api/access-rules', params);
    };
    this.get = function(id) {
      return ApiClient.get('/api/access-rules/' + id);
    };
    this.create = function(rule) {
      return ApiClient.post('/api/access-rules', rule);
    };
    this.update = function(id, rule) {
      return ApiClient.put('/api/access-rules/' + id, rule);
    };
    this.delete = function(id) {
      return ApiClient.delete('/api/access-rules/' + id);
    };
  });
