angular.module('app')
  .component('moduleListComponent', {
    templateUrl: 'app/modules/admin/module/module-list.template.html',
    controller: function($state, ModuleApiService) {
      var ctrl = this;
      ctrl.modules = [];
      ctrl.loading = true;
      ctrl.$onInit = function() {
        ModuleApiService.list().then(function(data) {
          ctrl.modules = data.content || data || [];
        }).catch(function() {
          ctrl.modules = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.deleteModule = function(id) {
        if (confirm('Are you sure you want to delete this module?')) {
          ModuleApiService.delete(id).then(function() {
            ctrl.modules = ctrl.modules.filter(function(m) { return m.id !== id; });
          });
        }
      };
    }
  });
