angular.module('app')
  .component('orderListComponent', {
    templateUrl: 'app/modules/ecommerce/order-list.template.html',
    controller: function($state, EcommerceApiService) {
      var ctrl = this;
      ctrl.orders = [];
      ctrl.loading = true;
      ctrl.$onInit = function() {
        EcommerceApiService.listOrders().then(function(data) {
          ctrl.orders = data.content || data || [];
        }).catch(function() {
          ctrl.orders = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.getStatusClass = function(status) {
        var map = { PENDING: 'badge-pending', PROCESSING: 'badge-processing', SHIPPED: 'badge-scheduled', DELIVERED: 'badge-completed', CANCELLED: 'badge-cancelled' };
        return map[status] || 'bg-secondary';
      };
    }
  });
