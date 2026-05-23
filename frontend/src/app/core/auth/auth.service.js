angular.module('app')
  .service('AuthService', function($http, $q, $state, TokenService, API_BASE_URL) {
    this.login = function(email, password) {
      var self = this;
      return $http.post(API_BASE_URL + '/api/auth/login', { email: email, password: password })
        .then(function(response) {
          var data = response.data;
          TokenService.setAccessToken(data.accessToken || data.token);
          TokenService.setRefreshToken(data.refreshToken);
          TokenService.setTokenType(data.tokenType || 'Bearer');
          if (data.user) {
            TokenService.setCurrentUser(data.user);
          } else {
            return self.me().then(function(user) {
              TokenService.setCurrentUser(user);
              return response;
            });
          }
          return response;
        });
    };

    this.register = function(name, email, password) {
      return $http.post(API_BASE_URL + '/api/auth/register', {
        name: name,
        email: email,
        password: password
      });
    };

    this.refreshToken = function() {
      var refreshToken = TokenService.getRefreshToken();
      if (!refreshToken) return $q.reject('No refresh token');
      return $http.post(API_BASE_URL + '/api/auth/refresh', { refreshToken: refreshToken })
        .then(function(response) {
          var data = response.data;
          TokenService.setAccessToken(data.accessToken || data.token);
          if (data.refreshToken) {
            TokenService.setRefreshToken(data.refreshToken);
          }
          return response;
        });
    };

    this.logout = function() {
      var token = TokenService.getAccessToken();
      TokenService.clearAll();
      if (token) {
        $http.post(API_BASE_URL + '/api/auth/logout', {}).finally(function() {
          $state.go('login');
        });
      } else {
        $state.go('login');
      }
    };

    this.me = function() {
      return $http.get(API_BASE_URL + '/api/auth/me').then(function(response) {
        return response.data;
      });
    };

    this.getCurrentUser = function() {
      return TokenService.getCurrentUser();
    };

    this.isAuthenticated = function() {
      return TokenService.isAuthenticated();
    };

    this.handleOAuth2Callback = function(params) {
      if (params.token) {
        TokenService.setAccessToken(params.token);
      }
      if (params.refreshToken) {
        TokenService.setRefreshToken(params.refreshToken);
      }
      if (params.tokenType) {
        TokenService.setTokenType(params.tokenType);
      }
      var self = this;
      return self.me().then(function(user) {
        TokenService.setCurrentUser(user);
        $state.go('dashboard');
      }).catch(function() {
        $state.go('login');
      });
    };
  });
