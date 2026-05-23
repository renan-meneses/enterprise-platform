angular.module('app')
  .service('WebSocketService', function($rootScope, $q, TokenService, WS_URL) {
    var self = this;
    var stompClient = null;
    var connected = false;
    var subscriptions = [];
    var reconnectTimer = null;

    this.connect = function() {
      var deferred = $q.defer();
      if (connected && stompClient) {
        deferred.resolve();
        return deferred.promise;
      }
      var socket = new SockJS(WS_URL);
      stompClient = Stomp.over(socket);
      stompClient.debug = null;
      var token = TokenService.getAccessToken();
      var headers = {};
      if (token) {
        headers.Authorization = 'Bearer ' + token;
      }
      stompClient.connect(headers, function(frame) {
        connected = true;
        $rootScope.$apply(function() {
          deferred.resolve(frame);
        });
      }, function(error) {
        connected = false;
        $rootScope.$apply(function() {
          deferred.reject(error);
        });
        self.scheduleReconnect();
      });
      return deferred.promise;
    };

    this.disconnect = function() {
      if (reconnectTimer) {
        clearTimeout(reconnectTimer);
        reconnectTimer = null;
      }
      if (stompClient && connected) {
        subscriptions.forEach(function(s) {
          if (s && s.unsubscribe) {
            try { s.unsubscribe(); } catch(e) {}
          }
        });
        subscriptions = [];
        stompClient.disconnect();
        connected = false;
      }
    };

    this.subscribe = function(topic, callback) {
      var self = this;
      if (!connected) {
        return this.connect().then(function() {
          return self.subscribe(topic, callback);
        });
      }
      var subscription = stompClient.subscribe(topic, function(message) {
        var body;
        try {
          body = JSON.parse(message.body);
        } catch(e) {
          body = message.body;
        }
        $rootScope.$apply(function() {
          callback(body);
        });
      });
      subscriptions.push(subscription);
      return $q.resolve(subscription);
    };

    this.scheduleReconnect = function() {
      var self = this;
      if (reconnectTimer) return;
      reconnectTimer = setTimeout(function() {
        reconnectTimer = null;
        if (!connected) {
          self.connect();
        }
      }, 5000);
    };

    this.isConnected = function() {
      return connected;
    };
  });
