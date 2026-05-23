angular.module('app')
  .factory('PermissionGuard', function($q, $state, $injector) {
    return {
      requirePermission: function(permissionCode) {
        var AuthService = $injector.get('AuthService');
        var PermissionService = $injector.get('PermissionService');
        if (!AuthService.isAuthenticated()) {
          $state.go('login');
          return $q.reject('Unauthenticated');
        }
        if (PermissionService.hasPermission(permissionCode)) {
          return $q.resolve(true);
        }
        $state.go('unauthorized');
        return $q.reject('Forbidden');
      },
      requireModule: function(moduleCode) {
        var AuthService = $injector.get('AuthService');
        var PermissionService = $injector.get('PermissionService');
        if (!AuthService.isAuthenticated()) {
          $state.go('login');
          return $q.reject('Unauthenticated');
        }
        if (PermissionService.hasModule(moduleCode)) {
          return $q.resolve(true);
        }
        $state.go('unauthorized');
        return $q.reject('Forbidden');
      }
    };
  });
