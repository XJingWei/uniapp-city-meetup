<template>
  <view class="wrap">
    <view class="flex">
      <view>
        <text class="label">MEET NEARBY</text>
        <text class="h">同城搭子</text>
      </view>
      <button class="btn" @click="editing = !editing">{{ editing ? '收起' : '发起约伴' }}</button>
    </view>
    <view class="flex row">
      <text class="small">演示身份 · {{ who }}</text>
      <button class="pill pale" @click="switchUser">切换身份</button>
    </view>
    <view v-if="error" class="warning" @click="refresh">{{ error }} · 点击刷新</view>
    <view class="card">
      <text class="label">从哪里出发 · 示例坐标</text>
      <view class="tabs">
        <button v-for="(p,i) in points" :key="p.place" :class="['pill','pale',{chosen:origin===i}]" @click="locate(i)">{{ p.place }}</button>
      </view>
      <text class="small">切换集合点可重新计算直线距离，无需手机定位。</text>
    </view>
    <view v-if="editing" class="card">
      <text class="lead">在{{ point.place }}发起约伴</text>
      <input v-model="title" class="field" placeholder="想做什么？" maxlength="50" />
      <text class="small">几小时后开始（1 到 720）</text>
      <input v-model="hours" type="number" class="field" />
      <text class="small">招募人数（1 到 100）</text>
      <input v-model="capacity" type="number" class="field" />
      <button class="btn" :disabled="saving" @click="create">发布活动</button>
    </view>
    <view class="tabs">
      <button v-for="d in [1,3,10,50]" :key="d" :class="['pill',{active:radius===d}]" @click="limit(d)">{{ d }} km</button>
      <button class="pill" @click="refresh">刷新</button>
    </view>
    <view v-for="o in listings" :key="o.id" class="card">
      <view class="flex">
        <text class="label">{{ o.place }} · {{ o.distance }} km</text>
        <text class="small">{{ o.time }}</text>
      </view>
      <text class="lead body">{{ o.title }}</text>
      <progress :percent="o.percent" activeColor="#06675a" backgroundColor="#e3eee9" />
      <view class="flex bottom">
        <text class="small">已报名 {{ o.attending }} / {{ o.capacity }} 人</text>
        <button :class="['btn',{pale:o.joined}]" :disabled="saving || o.closed || (!o.joined && o.attending>=o.capacity)" @click="join(o)">
          {{ o.closed ? '已开始' : o.joined ? '取消报名' : o.attending>=o.capacity ? '已满员' : '报名' }}
        </button>
      </view>
    </view>
    <view v-if="!rows.length && !error" class="card small">没有匹配的内容，试试调整筛选条件。</view>
  </view>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useBoard } from '../../api.js'

const users = ['小叶', '阿木', '小满']
const who = ref(users[0])
const editing = ref(false)
function switchUser() {
  who.value = users[(users.indexOf(who.value) + 1) % users.length]
  refresh()
}

const points = [
  { place: '江畔公园', lat: 23.114, lng: 113.321 },
  { place: '老城广场', lat: 23.129, lng: 113.264 },
  { place: '体育中心', lat: 23.140, lng: 113.324 }
]
const origin = ref(0)
const point = computed(() => points[origin.value])
const title = ref('')
const capacity = ref(5)
const hours = ref(24)
const radius = ref(10)
const {rows, refresh, submit, saving, error} = useBoard(() => ['/outings', {
  lat: point.value.lat, lng: point.value.lng, radius: radius.value, nickname: who.value
}])
const listings = computed(() => rows.value.map(o => {
  const d = new Date(o.starts)
  const time = (d.getMonth()+1)+'月'+d.getDate()+'日 '+d.getHours()+':'+String(d.getMinutes()).padStart(2,'0')
  return {...o, time, distance: o.km.toFixed(1), percent: Math.round(o.attending*100/o.capacity)}
}))
function locate(i) { origin.value = i; refresh() }
function limit(km) { radius.value = km; refresh() }
function create() {
  submit('/outings', {...point.value, title: title.value, capacity: Number(capacity.value),
    hours: Number(hours.value)}, 'POST', () => {
    title.value = ''
    editing.value = false
  })
}
function join(o) {
  const path = '/outings/'+o.id+'/guests'
  if (o.joined) submit(path+'?nickname='+encodeURIComponent(who.value), {}, 'DELETE')
  else submit(path, {nickname: who.value}, 'PUT')
}
onMounted(refresh)
</script>
<style>
.pale.chosen { background:#06675a; color:white; }
.bottom { margin-top:14px; }
</style>
