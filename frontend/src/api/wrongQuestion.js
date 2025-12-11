import request from '@/utils/request'

export function getWrongQuestions() {
  return request({
    url: '/wrong-question',
    method: 'get'
  })
}

export function removeWrongQuestion(questionId) {
  return request({
    url: `/wrong-question/${questionId}`,
    method: 'delete'
  })
}

export function clearWrongQuestions() {
  return request({
    url: '/wrong-question/clear',
    method: 'delete'
  })
}

