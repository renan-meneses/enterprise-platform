angular.module('app', ['ui.router'])
  .constant('API_BASE_URL', (window.ENV && window.ENV.API_BASE_URL) || 'http://localhost:8080')
  .constant('WS_URL', (window.ENV && window.ENV.WS_URL) || 'http://localhost:8080/ws');
