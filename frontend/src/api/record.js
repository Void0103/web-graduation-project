import request from '@/utils/request'

export function getMyRecords() {
  return request({
    url: '/exam/record/my',
    method: 'get'
  })
}

export function getMyCompletedRecords() {
  return request({
    url: '/exam/record/my/completed',
    method: 'get'
  })
}

export function getRecordDetail(recordId) {
  return request({
    url: `/exam/record/${recordId}`,
    method: 'get'
  })
}

export function deleteRecord(recordId) {
  return request({
    url: `/exam/record/${recordId}`,
    method: 'delete'
  })
}

