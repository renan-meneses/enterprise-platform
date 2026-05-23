angular.module('app')
  .service('ApiClient', function($http, API_BASE_URL) {
    this.get = function(path, params) {
      var config = {};
      if (params) config.params = params;
      return $http.get(API_BASE_URL + path, config).then(function(r) { return r.data; });
    };

    this.post = function(path, data) {
      return $http.post(API_BASE_URL + path, data).then(function(r) { return r.data; });
    };

    this.put = function(path, data) {
      return $http.put(API_BASE_URL + path, data).then(function(r) { return r.data; });
    };

    this.patch = function(path, data) {
      return $http.patch(API_BASE_URL + path, data).then(function(r) { return r.data; });
    };

    this.delete = function(path) {
      return $http.delete(API_BASE_URL + path).then(function(r) { return r.data; });
    };
  });
