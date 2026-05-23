angular.module('app')
  .component('userListComponent', {
    templateUrl: 'app/modules/users/user-list.template.html',
    controller: function($state, UserApiService) {
      var ctrl = this;
      ctrl.users = [];
      ctrl.loading = true;
      ctrl.search = '';
      ctrl.page = 0;
      ctrl.totalPages = 0;
      ctrl.loadUsers = function() {
        ctrl.loading = true;
        UserApiService.list({ search: ctrl.search, page: ctrl.page, size: 10 }).then(function(data) {
          ctrl.users = data.content || data || [];
          ctrl.totalPages = data.totalPages || 1;
        }).catch(function() {
          ctrl.users = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.$onInit = function() {
        ctrl.loadUsers();
      };
      ctrl.searchUsers = function() {
        ctrl.page = 0;
        ctrl.loadUsers();
      };
      ctrl.toggleUserStatus = function(user) {
        var newStatus = user.active === false ? true : false;
        UserApiService.update(user.id, { active: newStatus }).then(function() {
          user.active = newStatus;
        });
      };
      ctrl.goToPage = function(page) {
        if (page >= 0 && page < ctrl.totalPages) {
          ctrl.page = page;
          ctrl.loadUsers();
        }
      };
    }
  });
