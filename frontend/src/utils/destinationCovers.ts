
import tokyoCover from '../assets/account/tokyo.jpg'
export type DestinationCategory = 'domestic' | 'island' | 'nature' | 'international' | 'city'

export interface DestinationCover {
  id: string
  name: string
  location: string
  category: DestinationCategory
  image: string
  description: string
  highlights: string[]
}

export const destinationCategories = [
  { label: '国内热门', value: 'domestic' },
  { label: '海岛度假', value: 'island' },
  { label: '自然风光', value: 'nature' },
  { label: '城市旅行', value: 'city' },
  { label: '国际旅行', value: 'international' },
  { label: '全部目的地', value: 'all' }
] as const

export const destinationCovers: DestinationCover[] = [
  {
    id: 'hangzhou', name: '杭州西湖', location: '浙江 · 杭州', category: 'domestic',
    image: '/images/destinations/hangzhou-west-lake.jpg',
    description: '漫步西湖湖畔，欣赏湖光山色、雷峰塔与江南园林。',
    highlights: ['西湖十景', '雷峰塔', '苏堤']
  },
  {
    id: 'beijing', name: '北京故宫', location: '北京', category: 'domestic',
    image: '/images/destinations/beijing-forbidden-city.jpg',
    description: '走进紫禁城，感受红墙金瓦与恢宏的皇家建筑。',
    highlights: ['故宫博物院', '景山公园', '天安门']
  },
  {
    id: 'shanghai', name: '上海陆家嘴', location: '上海', category: 'city',
    image: '/images/destinations/shanghai-lujiazui.jpg',
    description: '欣赏黄浦江两岸天际线与现代都市夜景。',
    highlights: ['东方明珠', '上海中心', '外滩']
  },
  {
    id: 'chengdu', name: '成都熊猫基地', location: '四川 · 成都', category: 'domestic',
    image: '/images/destinations/chengdu-panda.jpg',
    description: '走进熊猫栖息环境，近距离了解大熊猫。',
    highlights: ['成都大熊猫繁育研究基地', '宽窄巷子', '锦里']
  },
  {
    id: 'chongqing', name: '重庆洪崖洞', location: '重庆', category: 'city',
    image: '/images/destinations/chongqing-hongyadong.jpg',
    description: '感受山城层叠街巷、江岸风光与璀璨夜景。',
    highlights: ['洪崖洞', '解放碑', '长江索道']
  },
  {
    id: 'guilin', name: '桂林漓江', location: '广西 · 桂林', category: 'nature',
    image: '/images/destinations/guilin-li-river.jpg',
    description: '乘船穿行喀斯特峰林，欣赏漓江山水。',
    highlights: ['漓江', '阳朔西街', '象鼻山']
  },
  {
    id: 'zhangjiajie', name: '张家界', location: '湖南 · 张家界', category: 'nature',
    image: '/images/destinations/zhangjiajie.jpg',
    description: '探索砂岩峰林、云海与山间森林步道。',
    highlights: ['国家森林公园', '天门山', '金鞭溪']
  },
  {
    id: 'xiamen', name: '厦门鼓浪屿', location: '福建 · 厦门', category: 'island',
    image: '/images/destinations/xiamen-gulangyu.jpg',
    description: '漫步海岛街巷，感受闽南建筑与海岸风光。',
    highlights: ['鼓浪屿', '环岛路', '沙坡尾']
  },
  {
    id: 'kyoto', name: '京都古街', location: '日本 · 京都', category: 'international',
    image: '/images/destinations/kyoto.jpg',
    description: '穿行传统町屋、寺院与石板街巷，感受京都风情。',
    highlights: ['清水寺', '祇园', '伏见稻荷大社']
  },
  {
  id: 'tokyo',
  name: '东京',
  location: '日本 · 东京',
  category: 'international',
  image: tokyoCover,
  description: '穿梭于现代都市与传统街区之间，感受东京独特的城市魅力。',
  highlights: ['浅草寺', '东京塔', '涩谷十字路口', '新宿御苑']
},
  {
    id: 'switzerland', name: '瑞士雪山', location: '欧洲 · 瑞士', category: 'nature',
    image: '/images/destinations/switzerland.jpg',
    description: '欣赏阿尔卑斯雪峰、草甸与澄澈湖泊。',
    highlights: ['少女峰', '因特拉肯', '马特洪峰']
  },
  {
    id: 'sanya', name: '三亚海岛', location: '海南 · 三亚', category: 'island',
    image: '/images/destinations/sanya-beach.jpg',
    description: '享受椰林、沙滩与热带海湾的悠闲假期。',
    highlights: ['亚龙湾', '蜈支洲岛', '天涯海角']
  },
  {
    id: 'istanbul', name: '伊斯坦布尔', location: '土耳其 · 伊斯坦布尔', category: 'international',
    image: '/images/destinations/istanbul.jpg',
    description: '探索欧亚交汇处的历史建筑、清真寺与海峡风光。',
    highlights: ['圣索菲亚大教堂', '蓝色清真寺', '大巴扎']
  },
  {
    id: 'bangkok', name: '曼谷大皇宫', location: '泰国 · 曼谷', category: 'international',
    image: '/images/destinations/bangkok.jpg',
    description: '欣赏泰国传统宫殿、佛寺与湄南河畔的城市风光。',
    highlights: ['大皇宫', '卧佛寺', '郑王庙']
  },
  {
    id: 'london', name: '伦敦大本钟', location: '英国 · 伦敦', category: 'international',
    image: '/images/destinations/london.jpg',
    description: '漫步泰晤士河畔，感受议会大厦与伦敦经典城市景观。',
    highlights: ['大本钟', '威斯敏斯特宫', '伦敦眼']
  },
  {
    id: 'paris', name: '巴黎埃菲尔铁塔', location: '法国 · 巴黎', category: 'international',
    image: '/images/destinations/paris.jpg',
    description: '欣赏埃菲尔铁塔与巴黎街区的浪漫城市风光。',
    highlights: ['埃菲尔铁塔', '塞纳河', '凯旋门']
  },
  {
    id: 'bali', name: '巴厘岛', location: '印度尼西亚 · 巴厘岛', category: 'island',
    image: '/images/destinations/bali.jpg',
    description: '体验热带海岸、寺庙与雨林交织的岛屿风情。',
    highlights: ['乌布', '海神庙', '金巴兰海滩']
  }
]

export function getDestinationCover(id: string): DestinationCover | undefined {
  return destinationCovers.find(item => item.id === id)
}

export function getDefaultDestinationCover(index = 0): string {
  return destinationCovers[((index % destinationCovers.length) + destinationCovers.length) % destinationCovers.length]!.image
}
