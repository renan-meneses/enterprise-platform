angular.module('app')
  .component('permissionListComponent', {
    templateUrl: 'app/modules/admin/permission/permission-list.template.html',
    controller: function($state, PermissionApiService) {
      var ctrl = this;
      ctrl.permissions = [];
      ctrl.loading = true;
      ctrl.$onInit = function() {
        PermissionApiService.list().then(function(data) {
          ctrl.permissions = data.content || data || [];
        }).catch(function() {
          ctrl.permissions = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.deletePermission = function(id) {
        if (confirm('Are you sure you want to delete this permission?')) {
          PermissionApiService.delete(id).then(function() {
            ctrl.permissions = ctrl.permissions.filter(function(p) { return p.id !== id; });
          });
        }
      };
    }
  });
