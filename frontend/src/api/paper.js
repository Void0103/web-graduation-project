import request from '@/utils/request'

// 获取已发布的试卷列表（供考生选择）
export function getPublishedPapers() {
  return request({
    url: '/exam/papers',
    method: 'get'
  })
}

export function getPaperInfo(paperId) {
  return request({
    url: `/exam/paper/${paperId}`,
    method: 'get'
  })
}
