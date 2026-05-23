angular.module('app')
  .component('sidebarComponent', {
    bindings: {
      currentUser: '<',
      onLogout: '&'
    },
    templateUrl: 'app/core/layout/sidebar.template.html',
    controller: function($scope, $state, PermissionService) {
      var ctrl = this;
      ctrl.isActive = function(state) {
        return $state.includes(state);
      };
      ctrl.toggleSidebar = function() {
        ctrl.sidebarOpen = !ctrl.sidebarOpen;
      };
      ctrl.canShow = function(moduleCode) {
        return PermissionService.hasModule(moduleCode) || PermissionService.isAdmin();
      };
    }
  });
