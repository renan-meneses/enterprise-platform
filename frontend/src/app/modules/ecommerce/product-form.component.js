angular.module('app')
  .component('productFormComponent', {
    templateUrl: 'app/modules/ecommerce/product-form.template.html',
    controller: function($state, $stateParams, EcommerceApiService) {
      var ctrl = this;
      ctrl.product = { name: '', description: '', price: 0, stockQuantity: 0, imageUrl: '', category: '', active: true };
      ctrl.categories = [];
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.isEdit = false;
      ctrl.$onInit = function() {
        EcommerceApiService.listCategories().then(function(data) {
          ctrl.categories = data.content || data || [];
        });
        if ($stateParams.id) {
          ctrl.isEdit = true;
          EcommerceApiService.getProduct($stateParams.id).then(function(data) {
            ctrl.product = data;
          }).catch(function() {
            $state.go('ecommerce.products');
          });
        }
      };
      ctrl.save = function() {
        ctrl.error = '';
        if (!ctrl.product.name || !ctrl.product.price) {
          ctrl.error = 'Name and price are required.';
          return;
        }
        ctrl.loading = true;
        var promise = ctrl.isEdit
          ? EcommerceApiService.updateProduct($stateParams.id, ctrl.product)
          : EcommerceApiService.createProduct(ctrl.product);
        promise.then(function() {
          $state.go('ecommerce.products');
        }).catch(function(err) {
          ctrl.error = (err.data && err.data.message) || 'Failed to save product.';
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancel = function() {
        $state.go('ecommerce.products');
      };
    }
  });
