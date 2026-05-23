angular.module('app')
  .component('productListComponent', {
    templateUrl: 'app/modules/ecommerce/product-list.template.html',
    controller: function($scope, EcommerceApiService, WebSocketService) {
      var ctrl = this;
      ctrl.products = [];
      ctrl.categories = [];
      ctrl.selectedCategory = '';
      ctrl.loading = true;
      ctrl.$onInit = function() {
        ctrl.loadProducts();
        EcommerceApiService.listCategories().then(function(data) {
          ctrl.categories = data.content || data || [];
        });
        WebSocketService.subscribe('/topic/products', function() {
          ctrl.loadProducts();
        });
      };
      ctrl.loadProducts = function() {
        ctrl.loading = true;
        var params = {};
        if (ctrl.selectedCategory) params.category = ctrl.selectedCategory;
        EcommerceApiService.listProducts(params).then(function(data) {
          ctrl.products = data.content || data || [];
        }).catch(function() {
          ctrl.products = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.addToCart = function(product) {
        EcommerceApiService.addToCart(product.id, 1).then(function() {
          alert(product.name + ' added to cart!');
        }).catch(function() {
          alert('Please login to add items to cart.');
        });
      };
    }
  });
