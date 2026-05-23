angular.module('app')
  .component('waitingQueueComponent', {
    templateUrl: 'app/modules/scheduling/waiting-queue.template.html',
    controller: function($scope, SchedulingApiService, WebSocketService) {
      var ctrl = this;
      ctrl.queue = [];
      ctrl.loading = true;
      ctrl.$onInit = function() {
        SchedulingApiService.getQueue().then(function(data) {
          ctrl.queue = data.content || data || [];
        }).catch(function() {
          ctrl.queue = [];
        }).finally(function() {
          ctrl.loading = false;
        });
        WebSocketService.subscribe('/topic/queue', function(data) {
          SchedulingApiService.getQueue().then(function(data) {
            ctrl.queue = data.content || data || [];
          });
        });
      };
      ctrl.getStatusClass = function(status) {
        var map = { WAITING: 'badge-pending', IN_PROGRESS: 'badge-processing', COMPLETED: 'badge-completed', CANCELLED: 'badge-cancelled' };
        return map[status] || 'bg-secondary';
      };
    }
  });
