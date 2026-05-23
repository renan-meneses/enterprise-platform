angular.module('app')
  .component('appointmentListComponent', {
    templateUrl: 'app/modules/scheduling/appointment-list.template.html',
    controller: function($state, SchedulingApiService) {
      var ctrl = this;
      ctrl.appointments = [];
      ctrl.loading = true;
      ctrl.$onInit = function() {
        SchedulingApiService.listAppointments().then(function(data) {
          ctrl.appointments = data.content || data || [];
        }).catch(function() {
          ctrl.appointments = [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancelAppointment = function(id) {
        if (confirm('Are you sure you want to cancel this appointment?')) {
          SchedulingApiService.updateAppointment(id, { status: 'CANCELLED' }).then(function() {
            var appt = ctrl.appointments.find(function(a) { return a.id === id; });
            if (appt) appt.status = 'CANCELLED';
          });
        }
      };
      ctrl.getStatusClass = function(status) {
        var map = { SCHEDULED: 'badge-scheduled', CONFIRMED: 'badge-confirmed', CANCELLED: 'badge-cancelled', COMPLETED: 'badge-completed', PENDING: 'badge-pending' };
        return map[status] || 'bg-secondary';
      };
    }
  });
