angular.module('app')
  .component('registerComponent', {
    templateUrl: 'app/modules/auth/register.template.html',
    controller: function($state, AuthService) {
      var ctrl = this;
      ctrl.name = '';
      ctrl.email = '';
      ctrl.password = '';
      ctrl.confirmPassword = '';
      ctrl.error = '';
      ctrl.success = '';
      ctrl.loading = false;
      ctrl.register = function() {
        ctrl.error = '';
        ctrl.success = '';
        if (!ctrl.name || !ctrl.email || !ctrl.password) {
          ctrl.error = 'All fields are required.';
          return;
        }
        if (ctrl.password !== ctrl.confirmPassword) {
          ctrl.error = 'Passwords do not match.';
          return;
        }
        if (ctrl.password.length < 6) {
          ctrl.error = 'Password must be at least 6 characters.';
          return;
        }
        ctrl.loading = true;
        AuthService.register(ctrl.name, ctrl.email, ctrl.password)
          .then(function() {
            ctrl.success = 'Registration successful! Redirecting to login...';
            setTimeout(function() {
              $state.go('login');
            }, 1500);
          })
          .catch(function(err) {
            ctrl.error = (err.data && err.data.message) || 'Registration failed. Please try again.';
          })
          .finally(function() {
            ctrl.loading = false;
          });
      };
    }
  });
