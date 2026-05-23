angular.module('app')
  .service('PermissionService', function(TokenService) {
    this.hasPermission = function(permissionCode) {
      var user = TokenService.getCurrentUser();
      if (!user) return false;
      if (user.role === 'ADMIN' || user.role === 'ROLE_ADMIN') return true;
      if (user.permissions && Array.isArray(user.permissions)) {
        return user.permissions.indexOf(permissionCode) !== -1 ||
               user.permissions.some(function(p) {
                 return p.code === permissionCode || p === permissionCode;
               });
      }
      return false;
    };

    this.hasModule = function(moduleCode) {
      var user = TokenService.getCurrentUser();
      if (!user) return false;
      if (user.role === 'ADMIN' || user.role === 'ROLE_ADMIN') return true;
      if (user.modules && Array.isArray(user.modules)) {
        return user.modules.some(function(m) {
          return (m.code && m.code === moduleCode) || m === moduleCode;
        });
      }
      return false;
    };

    this.hasRole = function(roleCode) {
      var user = TokenService.getCurrentUser();
      if (!user) return false;
      var userRole = user.role || user.roles;
      if (Array.isArray(userRole)) {
        return userRole.indexOf(roleCode) !== -1;
      }
      return userRole === roleCode;
    };

    this.canAccess = function(moduleCode, resource, action) {
      if (!moduleCode) return this.hasPermission(resource + ':' + action);
      var user = TokenService.getCurrentUser();
      if (!user) return false;
      if (user.role === 'ADMIN' || user.role === 'ROLE_ADMIN') return true;
      if (!this.hasModule(moduleCode)) return false;
      return this.hasPermission(resource + ':' + action);
    };

    this.isAdmin = function() {
      var user = TokenService.getCurrentUser();
      if (!user) return false;
      var role = user.role || '';
      return role === 'ADMIN' || role === 'ROLE_ADMIN';
    };
  });
