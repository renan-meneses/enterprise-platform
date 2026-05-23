angular.module('app')
  .component('moduleFormComponent', {
    templateUrl: 'app/modules/admin/module/module-form.template.html',
    controller: function($state, ModuleApiService) {
      var ctrl = this;
      ctrl.module = { code: '', name: '', description: '', active: true };
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.isEdit = false;
      ctrl.save = function() {
        ctrl.error = '';
        if (!ctrl.module.code || !ctrl.module.name) {
          ctrl.error = 'Code and name are required.';
          return;
        }
        ctrl.loading = true;
        ModuleApiService.create(ctrl.module).then(function() {
          $state.go('admin.modules');
        }).catch(function(err) {
          ctrl.error = (err.data && err.data.message) || 'Failed to create module.';
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancel = function() {
        $state.go('admin.modules');
      };
    }
  });
