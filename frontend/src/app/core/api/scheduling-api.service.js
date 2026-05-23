angular.module('app')
  .service('SchedulingApiService', function(ApiClient) {
    this.listAppointments = function(params) {
      return ApiClient.get('/api/scheduling/appointments', params);
    };
    this.getAppointment = function(id) {
      return ApiClient.get('/api/scheduling/appointments/' + id);
    };
    this.createAppointment = function(appointment) {
      return ApiClient.post('/api/scheduling/appointments', appointment);
    };
    this.updateAppointment = function(id, appointment) {
      return ApiClient.put('/api/scheduling/appointments/' + id, appointment);
    };
    this.deleteAppointment = function(id) {
      return ApiClient.delete('/api/scheduling/appointments/' + id);
    };
    this.getQueue = function(params) {
      return ApiClient.get('/api/scheduling/queue', params);
    };
    this.getResources = function(params) {
      return ApiClient.get('/api/scheduling/resources', params);
    };
  });
