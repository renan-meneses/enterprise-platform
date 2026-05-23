angular.module('app')
  .component('accessRuleEditComponent', {
    templateUrl: 'app/modules/admin/accessrule/access-rule-form.template.html',
    controller: function($state, $stateParams, AccessRuleApiService, ModuleApiService) {
      var ctrl = this;
      ctrl.rule = { role: '', moduleCode: '', resource: '', action: '', effect: 'ALLOW' };
      ctrl.modules = [];
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.isEdit = true;
      ctrl.$onInit = function() {
        ModuleApiService.list().then(function(data) {
          ctrl.modules = data.content || data || [];
        });
        AccessRuleApiService.get($stateParams.id).then(function(rule) {
          ctrl.rule = rule;
        }).catch(function() {
          $state.go('admin.access-rules');
        });
      };
      ctrl.save = function() {
        ctrl.error = '';
        if (!ctrl.rule.role) {
          ctrl.error = 'Role is required.';
          return;
        }
        ctrl.loading = true;
        AccessRuleApiService.update($stateParams.id, ctrl.rule).then(function() {
          $state.go('admin.access-rules');
        }).catch(function(err) {
          ctrl.error = (err.data && err.data.message) || 'Failed to update access rule.';
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancel = function() {
        $state.go('admin.access-rules');
      };
    }
  });
