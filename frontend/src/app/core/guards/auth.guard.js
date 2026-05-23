angular.module('app')
  .factory('AuthGuard', function($q, $state, $injector, AuthService) {
    return {
      requireAuth: function() {
        if (AuthService.isAuthenticated()) {
          return $q.resolve(true);
        }
        $state.go('login');
        return $q.reject('Unauthenticated');
      },
      requireAdmin: function() {
        if (AuthService.isAuthenticated()) {
          var PermissionService = $injector.get('PermissionService');
          if (PermissionService.isAdmin()) {
            return $q.resolve(true);
          }
          $state.go('unauthorized');
          return $q.reject('Not admin');
        }
        $state.go('login');
        return $q.reject('Unauthenticated');
      }
    };
  });
