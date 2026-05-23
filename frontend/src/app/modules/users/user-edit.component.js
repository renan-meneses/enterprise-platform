angular.module('app')
  .component('userEditComponent', {
    templateUrl: 'app/modules/users/user-form.template.html',
    controller: function($state, $stateParams, UserApiService, ModuleApiService, PermissionApiService) {
      var ctrl = this;
      ctrl.user = { name: '', email: '', password: '', role: 'USER', active: true, moduleIds: [], permissionIds: [] };
      ctrl.allModules = [];
      ctrl.allPermissions = [];
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.isEdit = true;
      ctrl.$onInit = function() {
        var id = $stateParams.id;
        ModuleApiService.list().then(function(data) {
          ctrl.allModules = data.content || data || [];
        });
        PermissionApiService.list().then(function(data) {
          ctrl.allPermissions = data.content || data || [];
        });
        UserApiService.get(id).then(function(user) {
          ctrl.user = user;
          ctrl.user.moduleIds = (user.modules || []).map(function(m) { return m.id || m; });
          ctrl.user.permissionIds = (user.permissions || []).map(function(p) { return p.id || p; });
          ctrl.user.password = '';
        }).catch(function() {
          $state.go('admin.users');
        });
      };
      ctrl.toggleModule = function(moduleId) {
        var idx = ctrl.user.moduleIds.indexOf(moduleId);
        if (idx === -1) { ctrl.user.moduleIds.push(moduleId); }
        else { ctrl.user.moduleIds.splice(idx, 1); }
      };
      ctrl.togglePermission = function(permId) {
        var idx = ctrl.user.permissionIds.indexOf(permId);
        if (idx === -1) { ctrl.user.permissionIds.push(permId); }
        else { ctrl.user.permissionIds.splice(idx, 1); }
      };
      ctrl.save = function() {
        ctrl.error = '';
        if (!ctrl.user.name || !ctrl.user.email) {
          ctrl.error = 'Name and email are required.';
          return;
        }
        ctrl.loading = true;
        var payload = angular.copy(ctrl.user);
        if (!payload.password) delete payload.password;
        UserApiService.update($stateParams.id, payload).then(function() {
          $state.go('admin.users');
        }).catch(function(err) {
          ctrl.error = (err.data && err.data.message) || 'Failed to update user.';
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancel = function() {
        $state.go('admin.users');
      };
    }
  });
