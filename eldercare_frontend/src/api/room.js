import request from '@/utils/request'

/**
 * 房间床位接口（仅管理员）
 */
// 房间
export function listRooms(params) {
  return request.get('/room/list', { params })
}

export function createRoom(data) {
  return request.post('/room', data)
}

export function updateRoom(id, data) {
  return request.put(`/room/${id}`, data)
}

export function deleteRoom(id) {
  return request.delete(`/room/${id}`)
}

// 床位
export function listBeds(params) {
  return request.get('/room/bed/list', { params })
}

export function createBed(data) {
  return request.post('/room/bed', data)
}

export function deleteBed(id) {
  return request.delete(`/room/bed/${id}`)
}

export function assignBed(elderId, bedId) {
  return request.post('/room/bed/assign', null, { params: { elderId, bedId } })
}

export function changeBed(elderId, newBedId) {
  return request.post('/room/bed/change', null, { params: { elderId, newBedId } })
}
