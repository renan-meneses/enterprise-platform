angular.module('app')
  .component('appointmentFormComponent', {
    templateUrl: 'app/modules/scheduling/appointment-form.template.html',
    controller: function($state, $stateParams, SchedulingApiService) {
      var ctrl = this;
      ctrl.appointment = { clientName: '', professionalName: '', dateTime: '', notes: '', status: 'SCHEDULED' };
      ctrl.error = '';
      ctrl.loading = false;
      ctrl.isEdit = false;
      ctrl.$onInit = function() {
        if ($stateParams.id) {
          ctrl.isEdit = true;
          SchedulingApiService.getAppointment($stateParams.id).then(function(data) {
            ctrl.appointment = data;
            if (ctrl.appointment.dateTime) {
              ctrl.appointment.dateTime = new Date(ctrl.appointment.dateTime).toISOString().slice(0, 16);
            }
          }).catch(function() {
            $state.go('scheduling.appointments');
          });
        }
      };
      ctrl.save = function() {
        ctrl.error = '';
        if (!ctrl.appointment.clientName || !ctrl.appointment.dateTime) {
          ctrl.error = 'Client name and date/time are required.';
          return;
        }
        ctrl.loading = true;
        var promise = ctrl.isEdit
          ? SchedulingApiService.updateAppointment($stateParams.id, ctrl.appointment)
          : SchedulingApiService.createAppointment(ctrl.appointment);
        promise.then(function() {
          $state.go('scheduling.appointments');
        }).catch(function(err) {
          ctrl.error = (err.data && err.data.message) || 'Failed to save appointment.';
        }).finally(function() {
          ctrl.loading = false;
        });
      };
      ctrl.cancel = function() {
        $state.go('scheduling.appointments');
      };
    }
  });
