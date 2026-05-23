angular.module('app')
  .component('oauth2CallbackComponent', {
    templateUrl: 'app/modules/auth/oauth2-callback.template.html',
    controller: function($state, $stateParams, AuthService) {
      var ctrl = this;
      ctrl.message = 'Processing authentication...';
      ctrl.$onInit = function() {
        AuthService.handleOAuth2Callback($stateParams)
          .catch(function() {
            ctrl.message = 'Authentication failed. Redirecting...';
            setTimeout(function() {
              $state.go('login');
            }, 2000);
          });
      };
    }
  });
