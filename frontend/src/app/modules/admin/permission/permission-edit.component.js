angular.module('app')
  .component('permissionEditComponent', {
    templateUrl: 'app/modules/admin/permission/permission-form.template.html',
    controller: function($state, $stateParams, PermissionApiService) {
      var ctrl = this;
      ctrl.permission = { code: '', name: '', description: '' };
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.isEdit = true;
      ctrl.$onInit = function() {
        PermissionApiService.get($stateParams.id).then(function(perm) {
          ctrl.permission = perm;
        }).catch(function() {
          $state.go('admin.permissions');
        });
      };
      ctrl.save = function() {
        ctrl.error = '';
        if (!ctrl.permission.code || !ctrl.permission.name) {
          ctrl.error = 'Code and name are required.';
          return;
        }
        ctrl.loading = true;
        PermissionApiService.update($stateParams.id, ctrl.permission).then(function() {
          $state.go('admin.permissions');
        }).catch(function(err) {
          ctrl.error = (err.data && err.data.message) || 'Failed to update permission.';
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancel = function() {
        $state.go('admin.permissions');
      };
    }
  });
