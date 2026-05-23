angular.module('app')
  .component('orderDetailComponent', {
    templateUrl: 'app/modules/ecommerce/order-detail.template.html',
    controller: function($state, $stateParams, EcommerceApiService) {
      var ctrl = this;
      ctrl.order = {};
      ctrl.loading = true;
      ctrl.$onInit = function() {
        EcommerceApiService.getOrder($stateParams.id).then(function(data) {
          ctrl.order = data;
        }).catch(function() {
          $state.go('ecommerce.orders');
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancelOrder = function() {
        if (confirm('Are you sure you want to cancel this order?')) {
          EcommerceApiService.updateOrder($stateParams.id, { status: 'CANCELLED' }).then(function() {
            ctrl.order.status = 'CANCELLED';
          });
        }
      };
      ctrl.getStatusClass = function(status) {
        var map = { PENDING: 'badge-pending', PROCESSING: 'badge-processing', SHIPPED: 'badge-scheduled', DELIVERED: 'badge-completed', CANCELLED: 'badge-cancelled' };
        return map[status] || 'bg-secondary';
      };
    }
  });
