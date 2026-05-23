angular.module('app')
  .component('moduleEditComponent', {
    templateUrl: 'app/modules/admin/module/module-form.template.html',
    controller: function($state, $stateParams, ModuleApiService) {
      var ctrl = this;
      ctrl.module = { code: '', name: '', description: '', active: true };
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.isEdit = true;
      ctrl.$onInit = function() {
        ModuleApiService.get($stateParams.id).then(function(mod) {
          ctrl.module = mod;
        }).catch(function() {
          $state.go('admin.modules');
        });
      };
      ctrl.save = function() {
        ctrl.error = '';
        if (!ctrl.module.code || !ctrl.module.name) {
          ctrl.error = 'Code and name are required.';
          return;
        }
        ctrl.loading = true;
        ModuleApiService.update($stateParams.id, ctrl.module).then(function() {
          $state.go('admin.modules');
        }).catch(function(err) {
          ctrl.error = (err.data && err.data.message) || 'Failed to update module.';
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancel = function() {
        $state.go('admin.modules');
      };
    }
  });
