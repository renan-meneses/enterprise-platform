angular.module('app')
  .service('EcommerceApiService', function(ApiClient) {
    this.listProducts = function(params) {
      return ApiClient.get('/api/ecommerce/products', params);
    };
    this.getProduct = function(id) {
      return ApiClient.get('/api/ecommerce/products/' + id);
    };
    this.createProduct = function(product) {
      return ApiClient.post('/api/ecommerce/products', product);
    };
    this.updateProduct = function(id, product) {
      return ApiClient.put('/api/ecommerce/products/' + id, product);
    };
    this.deleteProduct = function(id) {
      return ApiClient.delete('/api/ecommerce/products/' + id);
    };
    this.listCategories = function(params) {
      return ApiClient.get('/api/ecommerce/categories', params);
    };
    this.getCart = function() {
      return ApiClient.get('/api/ecommerce/cart');
    };
    this.addToCart = function(productId, quantity) {
      return ApiClient.post('/api/ecommerce/cart/items', { productId: productId, quantity: quantity || 1 });
    };
    this.updateCartItem = function(itemId, quantity) {
      return ApiClient.put('/api/ecommerce/cart/items/' + itemId, { quantity: quantity });
    };
    this.removeFromCart = function(itemId) {
      return ApiClient.delete('/api/ecommerce/cart/items/' + itemId);
    };
    this.checkout = function() {
      return ApiClient.post('/api/ecommerce/checkout', {});
    };
    this.listOrders = function(params) {
      return ApiClient.get('/api/ecommerce/orders', params);
    };
    this.getOrder = function(id) {
      return ApiClient.get('/api/ecommerce/orders/' + id);
    };
    this.updateOrder = function(id, order) {
      return ApiClient.put('/api/ecommerce/orders/' + id, order);
    };
    this.listPayments = function(params) {
      return ApiClient.get('/api/ecommerce/payments', params);
    };
  });
