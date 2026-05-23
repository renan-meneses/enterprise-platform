angular.module('app')
  .component('loginComponent', {
    templateUrl: 'app/modules/auth/login.template.html',
    controller: function($state, AuthService) {
      var ctrl = this;
      ctrl.email = '';
      ctrl.password = '';
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.login = function() {
        ctrl.error = '';
        if (!ctrl.email || !ctrl.password) {
          ctrl.error = 'Email and password are required.';
          return;
        }
        ctrl.loading = true;
        AuthService.login(ctrl.email, ctrl.password)
          .then(function() {
            $state.go('dashboard');
          })
          .catch(function(err) {
            ctrl.error = (err.data && err.data.message) || 'Login failed. Please check your credentials.';
          })
          .finally(function() {
            ctrl.loading = false;
          });
      };
    }
  });
