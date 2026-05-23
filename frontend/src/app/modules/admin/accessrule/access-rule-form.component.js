angular.module('app')
  .component('accessRuleFormComponent', {
    templateUrl: 'app/modules/admin/accessrule/access-rule-form.template.html',
    controller: function($state, AccessRuleApiService, ModuleApiService) {
      var ctrl = this;
      ctrl.rule = { role: '', moduleCode: '', resource: '', action: '', effect: 'ALLOW' };
      ctrl.modules = [];
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.isEdit = false;
      ctrl.$onInit = function() {
        ModuleApiService.list().then(function(data) {
          ctrl.modules = data.content || data || [];
        });
      };
      ctrl.save = function() {
        ctrl.error = '';
        if (!ctrl.rule.role) {
          ctrl.error = 'Role is required.';
          return;
        }
        ctrl.loading = true;
        AccessRuleApiService.create(ctrl.rule).then(function() {
          $state.go('admin.access-rules');
        }).catch(function(err) {
          ctrl.error = (err.data && err.data.message) || 'Failed to create access rule.';
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancel = function() {
        $state.go('admin.access-rules');
      };
    }
  });
