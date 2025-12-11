import request from '@/utils/request'

export function startExam(paperId) {
  return request({
    url: `/exam/start/${paperId}`,
    method: 'post'
  })
}

export function continueExam(recordId) {
  return request({
    url: `/exam/continue/${recordId}`,
    method: 'get'
  })
}

export function submitExamApi(recordId, answers) {
  return request({
    url: `/exam/submit/${recordId}`,
    method: 'post',
    data: answers
  })
}

export function getExamResult(recordId) {
  return request({
    url: `/exam/result/${recordId}`,
    method: 'get'
  })
}
