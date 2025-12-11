import request from '@/utils/request'

export function getQuestionList(params) {
  return request({
    url: '/question/list',
    method: 'get',
    params
  })
}
