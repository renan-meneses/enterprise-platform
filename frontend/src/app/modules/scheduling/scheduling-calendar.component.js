angular.module('app')
  .component('schedulingCalendarComponent', {
    templateUrl: 'app/modules/scheduling/scheduling-calendar.template.html',
    controller: function($scope, SchedulingApiService, WebSocketService) {
      var ctrl = this;
      ctrl.currentDate = new Date();
      ctrl.weekDays = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
      ctrl.calendarDays = [];
      ctrl.appointments = [];
      ctrl.loading = true;

      ctrl.$onInit = function() {
        ctrl.buildCalendar();
        ctrl.loadAppointments();
        WebSocketService.subscribe('/topic/appointments', function(data) {
          ctrl.loadAppointments();
        });
      };

      ctrl.buildCalendar = function() {
        ctrl.calendarDays = [];
        var year = ctrl.currentDate.getFullYear();
        var month = ctrl.currentDate.getMonth();
        var firstDay = new Date(year, month, 1).getDay();
        var daysInMonth = new Date(year, month + 1, 0).getDate();
        var daysInPrevMonth = new Date(year, month, 0).getDate();

        for (var i = firstDay - 1; i >= 0; i--) {
          ctrl.calendarDays.push({ day: daysInPrevMonth - i, otherMonth: true, date: new Date(year, month - 1, daysInPrevMonth - i) });
        }
        for (var d = 1; d <= daysInMonth; d++) {
          var date = new Date(year, month, d);
          ctrl.calendarDays.push({ day: d, otherMonth: false, date: date, today: ctrl.isToday(date) });
        }
        var remaining = 42 - ctrl.calendarDays.length;
        for (var r = 1; r <= remaining; r++) {
          ctrl.calendarDays.push({ day: r, otherMonth: true, date: new Date(year, month + 1, r) });
        }
      };

      ctrl.isToday = function(date) {
        var now = new Date();
        return date.getDate() === now.getDate() && date.getMonth() === now.getMonth() && date.getFullYear() === now.getFullYear();
      };

      ctrl.loadAppointments = function() {
        SchedulingApiService.listAppointments().then(function(data) {
          ctrl.appointments = data.content || data || [];
        }).finally(function() {
          ctrl.loading = false;
        });
      };

      ctrl.prevMonth = function() {
        ctrl.currentDate.setMonth(ctrl.currentDate.getMonth() - 1);
        ctrl.buildCalendar();
      };

      ctrl.nextMonth = function() {
        ctrl.currentDate.setMonth(ctrl.currentDate.getMonth() + 1);
        ctrl.buildCalendar();
      };

      ctrl.getAppointmentsForDay = function(date) {
        if (!ctrl.appointments || !date) return [];
        return ctrl.appointments.filter(function(a) {
          var aDate = new Date(a.dateTime || a.date || a.startTime);
          return aDate.getDate() === date.getDate() &&
                 aDate.getMonth() === date.getMonth() &&
                 aDate.getFullYear() === date.getFullYear();
        });
      };
    }
  });
