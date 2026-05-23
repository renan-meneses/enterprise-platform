angular.module('app')
  .service('AuthApiService', function(ApiClient) {
    this.login = function(email, password) {
      return ApiClient.post('/api/auth/login', { email: email, password: password });
    };
    this.register = function(name, email, password) {
      return ApiClient.post('/api/auth/register', { name: name, email: email, password: password });
    };
    this.refresh = function(refreshToken) {
      return ApiClient.post('/api/auth/refresh', { refreshToken: refreshToken });
    };
    this.logout = function() {
      return ApiClient.post('/api/auth/logout', {});
    };
    this.me = function() {
      return ApiClient.get('/api/auth/me');
    };
  });
