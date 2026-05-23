angular.module('app')
  .config(function($httpProvider, $urlRouterProvider, $locationProvider) {
    $httpProvider.interceptors.push('AuthInterceptor');
    $urlRouterProvider.otherwise('/not-found');
    $locationProvider.html5Mode(false);
  });
