angular.module('app')
  .component('accessRuleListComponent', {
    templateUrl: 'app/modules/admin/accessrule/access-rule-list.template.html',
    controller: function($state, AccessRuleApiService) {
      var ctrl = this;
      ctrl.rules = [];
      ctrl.loading = true;
      ctrl.$onInit = function() {
        AccessRuleApiService.list().then(function(data) {
          ctrl.rules = data.content || data || [];
        }).catch(function() {
          ctrl.rules = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.deleteRule = function(id) {
        if (confirm('Are you sure you want to delete this access rule?')) {
          AccessRuleApiService.delete(id).then(function() {
            ctrl.rules = ctrl.rules.filter(function(r) { return r.id !== id; });
          });
        }
      };
    }
  });
