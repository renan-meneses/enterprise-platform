angular.module('app')
  .component('cartComponent', {
    templateUrl: 'app/modules/ecommerce/cart.template.html',
    controller: function($state, EcommerceApiService) {
      var ctrl = this;
      ctrl.cartItems = [];
      ctrl.cartTotal = 0;
      ctrl.loading = true;
      ctrl.$onInit = function() {
        ctrl.loadCart();
      };
      ctrl.loadCart = function() {
        ctrl.loading = true;
        EcommerceApiService.getCart().then(function(data) {
          ctrl.cartItems = data.items || data || [];
          ctrl.cartTotal = data.totalPrice || 0;
          if (!data.items && Array.isArray(data)) {
            ctrl.cartTotal = data.reduce(function(sum, item) {
              return sum + (item.price || item.productPrice || 0) * (item.quantity || 1);
            }, 0);
          }
        }).catch(function() {
          ctrl.cartItems = [];
          ctrl.cartTotal = 0;
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.updateQuantity = function(item, quantity) {
        if (quantity < 1) return;
        item.quantity = quantity;
        EcommerceApiService.updateCartItem(item.id || item.productId, quantity).then(function() {
          ctrl.loadCart();
        });
      };
      ctrl.removeItem = function(itemId) {
        if (confirm('Remove this item from cart?')) {
          EcommerceApiService.removeFromCart(itemId).then(function() {
            ctrl.loadCart();
          });
        }
      };
      ctrl.checkout = function() {
        EcommerceApiService.checkout().then(function(order) {
          $state.go('ecommerce.orders.detail', { id: order.id || order.orderId });
        }).catch(function(err) {
          alert((err.data && err.data.message) || 'Checkout failed.');
        });
      };
    }
  });
