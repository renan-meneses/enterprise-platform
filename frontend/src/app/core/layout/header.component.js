angular.module('app')
  .component('headerComponent', {
    bindings: {
      currentUser: '<',
      onLogout: '&'
    },
    templateUrl: 'app/core/layout/header.template.html',
    controller: function() {
      var ctrl = this;
      ctrl.toggleSidebar = function() {
        var sidebar = document.querySelector('.sidebar');
        if (sidebar) {
          sidebar.classList.toggle('open');
        }
      };
    }
  });
