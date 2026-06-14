import axios from 'axios'

const API_URL = 'http://localhost:8080/api/v1/students'

export const getAllStudents = () => axios.get(API_URL)
export const createStudent = (data) => axios.post(API_URL, data)
export const updateStudent = (id, data) => axios.put(`${API_URL}/${id}`, data)
export const patchStudent = (id, data) => axios.patch(`${API_URL}/${id}`, data)
export const deleteStudent = (id) => axios.delete(`${API_URL}/${id}`)




//var xhr = new XMLHttpRequest();
// xhr.open("GET", "http://localhost:8080/api/v1/students", true);
// xhr.onreadystatechange = function () {
//     if (xhr.readyState == 4 && xhr.status == 200) {
//         var students = JSON.parse(xhr.responseText); // MANUEL DÖNÜŞÜM!
//         console.log(students);
//     }
// };
// xhr.send();


//fetch('http://localhost:8080/api/v1/students')
//   .then(response => {
//     if (!response.ok) { // HATA KONTROLÜ MANUEL!
//       throw new Error('Bir sorun oluştu');
//     }
//     return response.json(); // MANUEL JSON PARSE!
//   })
//   .then(data => console.log(data))
//   .catch(error => console.error(error));