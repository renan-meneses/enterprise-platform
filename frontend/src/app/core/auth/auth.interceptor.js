angular.module('app')
  .factory('AuthInterceptor', function($q, $injector) {
    return {
      request: function(config) {
        var TokenService = $injector.get('TokenService');
        var token = TokenService.getAccessToken();
        if (token) {
          var tokenType = TokenService.getTokenType();
          config.headers.Authorization = tokenType + ' ' + token;
        }
        return config;
      },
      responseError: function(rejection) {
        if (rejection.status === 401) {
          var $state = $injector.get('$state');
          var AuthService = $injector.get('AuthService');
          var TokenService = $injector.get('TokenService');
          if (TokenService.getRefreshToken()) {
            return AuthService.refreshToken().then(function() {
              var $http = $injector.get('$http');
              var token = TokenService.getAccessToken();
              var tokenType = TokenService.getTokenType();
              rejection.config.headers.Authorization = tokenType + ' ' + token;
              return $http(rejection.config);
            }).catch(function() {
              AuthService.logout();
              return $q.reject(rejection);
            });
          } else {
            AuthService.logout();
          }
        }
        return $q.reject(rejection);
      }
    };
  });
