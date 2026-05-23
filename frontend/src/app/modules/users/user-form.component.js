angular.module('app')
  .component('userFormComponent', {
    templateUrl: 'app/modules/users/user-form.template.html',
    controller: function($state, UserApiService, ModuleApiService, PermissionApiService) {
      var ctrl = this;
      ctrl.user = { name: '', email: '', password: '', role: 'USER', active: true, moduleIds: [], permissionIds: [] };
      ctrl.allModules = [];
      ctrl.allPermissions = [];
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.isEdit = false;
      ctrl.$onInit = function() {
        ModuleApiService.list().then(function(data) {
          ctrl.allModules = data.content || data || [];
        });
        PermissionApiService.list().then(function(data) {
          ctrl.allPermissions = data.content || data || [];
        });
      };
      ctrl.toggleModule = function(moduleId) {
        var idx = ctrl.user.moduleIds.indexOf(moduleId);
        if (idx === -1) {
          ctrl.user.moduleIds.push(moduleId);
        } else {
          ctrl.user.moduleIds.splice(idx, 1);
        }
      };
      ctrl.togglePermission = function(permId) {
        var idx = ctrl.user.permissionIds.indexOf(permId);
        if (idx === -1) {
          ctrl.user.permissionIds.push(permId);
        } else {
          ctrl.user.permissionIds.splice(idx, 1);
        }
      };
      ctrl.save = function() {
        ctrl.error = '';
        if (!ctrl.user.name || !ctrl.user.email) {
          ctrl.error = 'Name and email are required.';
          return;
        }
        ctrl.loading = true;
        UserApiService.create(ctrl.user).then(function() {
          $state.go('admin.users');
        }).catch(function(err) {
          ctrl.error = (err.data && err.data.message) || 'Failed to create user.';
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancel = function() {
        $state.go('admin.users');
      };
    }
  });
