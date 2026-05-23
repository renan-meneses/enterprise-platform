angular.module('app')
  .component('permissionFormComponent', {
    templateUrl: 'app/modules/admin/permission/permission-form.template.html',
    controller: function($state, PermissionApiService) {
      var ctrl = this;
      ctrl.permission = { code: '', name: '', description: '' };
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.isEdit = false;
      ctrl.save = function() {
        ctrl.error = '';
        if (!ctrl.permission.code || !ctrl.permission.name) {
          ctrl.error = 'Code and name are required.';
          return;
        }
        ctrl.loading = true;
        PermissionApiService.create(ctrl.permission).then(function() {
          $state.go('admin.permissions');
        }).catch(function(err) {
          ctrl.error = (err.data && err.data.message) || 'Failed to create permission.';
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancel = function() {
        $state.go('admin.permissions');
      };
    }
  });
