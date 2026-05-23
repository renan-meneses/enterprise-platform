angular.module('app')
  .component('mainLayoutComponent', {
    templateUrl: 'app/core/layout/main-layout.template.html',
    controller: function($scope, AuthService, $state) {
      var ctrl = this;
      ctrl.$onInit = function() {
        if (!AuthService.isAuthenticated()) {
          $state.go('login');
          return;
        }
        ctrl.currentUser = AuthService.getCurrentUser();
      };
      ctrl.logout = function() {
        AuthService.logout();
      };
    }
  });
