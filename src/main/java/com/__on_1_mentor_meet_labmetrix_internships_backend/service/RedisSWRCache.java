package com.__on_1_mentor_meet_labmetrix_internships_backend.service;
import java.time.*; import java.util.*; import java.util.concurrent.*; import java.util.function.Supplier;
import com.fasterxml.jackson.databind.ObjectMapper; import org.springframework.data.redis.core.StringRedisTemplate; import org.springframework.data.redis.core.script.DefaultRedisScript; import org.springframework.stereotype.Service; import jakarta.annotation.PreDestroy;
@Service
public class RedisSWRCache {
 private final StringRedisTemplate redis; private final ObjectMapper json;
 private final ExecutorService pool=new ThreadPoolExecutor(2,4,30,TimeUnit.SECONDS,new ArrayBlockingQueue<>(100),new ThreadPoolExecutor.AbortPolicy());
 public RedisSWRCache(StringRedisTemplate redis,ObjectMapper json){this.redis=redis;this.json=json;}
 public record Entry(long soft,long hard,String payload){}
 private static final DefaultRedisScript<Long> RELEASE=new DefaultRedisScript<>("if redis.call('get',KEYS[1])==ARGV[1] then return redis.call('del',KEYS[1]) else return 0 end",Long.class);
 private static final DefaultRedisScript<Long> WRITE=new DefaultRedisScript<>("if redis.call('get',KEYS[2])==ARGV[1] then redis.call('psetex',KEYS[1],ARGV[2],ARGV[3]); return 1 else return 0 end",Long.class);
 private String key(String k){return "mm:cache:{"+k+"}";}
 private Entry read(String k){try{String s=redis.opsForValue().get(k);return s==null?null:json.readValue(s,Entry.class);}catch(Exception e){return null;}}
 private <T>T decode(Entry e,Class<T> type){try{return json.readValue(e.payload(),type);}catch(Exception ex){throw new IllegalStateException(ex);}}
 public <T>T get(String name,Class<T> type,Supplier<T> loader){String k=key(name); Entry e=read(k);long now=System.currentTimeMillis();if(e!=null&&now<e.hard()){if(now>=e.soft()-10000)try{pool.execute(()->{try{load(k,type,loader,false);}catch(RuntimeException ignored){}});}catch(RejectedExecutionException ignored){} return decode(e,type);}return load(k,type,loader,true);}
 private <T>T load(String k,Class<T> type,Supplier<T> loader,boolean wait){String token=UUID.randomUUID().toString();String lock=k+":lock"; boolean acquired;try{acquired=Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(lock,token,Duration.ofSeconds(30)));}catch(RuntimeException e){if(wait)throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,"Cache unavailable");return null;}if(!acquired){if(!wait)return null;for(int i=0;i<20;i++){try{Thread.sleep(50);}catch(InterruptedException e){Thread.currentThread().interrupt();break;}Entry v=read(k);if(v!=null&&System.currentTimeMillis()<v.hard())return decode(v,type);}throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,"Refresh in progress");}try{Entry old=read(k);if(old!=null&&System.currentTimeMillis()<old.soft()-10000)return decode(old,type);T value=loader.get();long now=System.currentTimeMillis(),soft=60000+ThreadLocalRandom.current().nextLong(-10000,10001),hard=soft+120000;try{redis.execute(WRITE,List.of(k,lock),token,Long.toString(hard),json.writeValueAsString(new Entry(now+soft,now+hard,json.writeValueAsString(value))));}catch(Exception ignored){}return value;}finally{try{redis.execute(RELEASE,List.of(lock),token);}catch(RuntimeException ignored){}}}
 public void invalidate(String name){String k=key(name);redis.delete(List.of(k,k+":lock"));}
 @PreDestroy public void close(){pool.shutdownNow();}
}