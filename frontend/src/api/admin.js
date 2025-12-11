import request from '@/utils/request'

// 试卷管理
export function getPapers() {
  return request({
    url: '/admin/paper',
    method: 'get'
  })
}

export function getPaper(id) {
  return request({
    url: `/admin/paper/${id}`,
    method: 'get'
  })
}

export function createPaper(data) {
  return request({
    url: '/admin/paper',
    method: 'post',
    data
  })
}

export function updatePaper(id, data) {
  return request({
    url: `/admin/paper/${id}`,
    method: 'put',
    data
  })
}

export function deletePaper(id) {
  return request({
    url: `/admin/paper/${id}`,
    method: 'delete'
  })
}

// 题目管理
export function getQuestions(params) {
  return request({
    url: '/admin/question',
    method: 'get',
    params
  })
}

export function getQuestion(id) {
  return request({
    url: `/admin/question/${id}`,
    method: 'get'
  })
}

export function createQuestion(data) {
  return request({
    url: '/admin/question',
    method: 'post',
    data
  })
}

export function updateQuestion(id, data) {
  return request({
    url: `/admin/question/${id}`,
    method: 'put',
    data
  })
}

export function deleteQuestion(id) {
  return request({
    url: `/admin/question/${id}`,
    method: 'delete'
  })
}

// 统计
export function getOverallStatistics() {
  return request({
    url: '/admin/statistics/overall',
    method: 'get'
  })
}

export function getPaperStatistics(paperId) {
  return request({
    url: `/admin/statistics/paper/${paperId}`,
    method: 'get'
  })
}

export function getDailyStatistics() {
  return request({
    url: '/admin/statistics/daily',
    method: 'get'
  })
}

export function getScoreDistribution() {
  return request({
    url: '/admin/statistics/score-distribution',
    method: 'get'
  })
}

export function getPaperStatisticsList() {
  return request({
    url: '/admin/statistics/papers',
    method: 'get'
  })
}

export function getUserStatisticsList() {
  return request({
    url: '/admin/statistics/users',
    method: 'get'
  })
}

