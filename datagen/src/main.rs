use hex_color::HexColor;
use itertools::Itertools;
use serde::Deserialize;
use serde_json::{Value, json};
use std::{
  collections::{HashMap, HashSet},
  fs,
};

#[derive(Deserialize)]
struct Config {
  world: Vec<Vec<String>>,
  palette: HashMap<String, HashMap<String, String>>,
  temp: Vec<f64>,
}

const COLOR: &str = "../.gradle/projects/server/run/config/world_preview/biome-colors.json";
const ROOT: &str = "../res/server/data/hrt_worldgen/lithostitched/biome_injector/generated";

fn main() {
  fs::remove_dir_all(ROOT);
  fs::create_dir(ROOT).unwrap();

  let mut cfg = toml::from_str::<Config>(&fs::read_to_string("../biomes.toml").unwrap()).unwrap();

  cfg.world.insert(0, cfg.world.first().unwrap().clone());
  cfg.world.push(cfg.world.last().unwrap().clone());

  let flat_palette: HashMap<String, String> = cfg.palette.clone().into_values().flatten().collect();

  let mut fuck = vec![];
  let mut colors: HashMap<String, Value> = HashMap::new();
  for (k, v) in cfg.palette.clone().into_values().flatten().sorted_by_key(|i| i.1.clone()) {
    let c = format!("#{:.3}", format!("{:x}", md5::compute(&v)));
    if fuck.contains(&c) && k.starts_with("#") {
      println!("FUCKKKKKKKKKKKKK {k} = {v}");
    } else if k.starts_with("#") && *k != c {
      println!("\"{c}\" = \"{v}\"");
    }
    fuck.push(c.clone());
    let c = HexColor::parse(&c).unwrap();
    colors.insert(v.replace("!", ""), json!({
      "r": &c.r,
      "g": &c.g,
      "b": &c.b,
      "cave": false
    }));
  }
  fs::write(COLOR, serde_json::to_string(&colors).unwrap()).unwrap();

  let temp = cfg.temp.into_iter().tuple_windows().collect::<Vec<(_, _)>>();

  for (id, t, v, i) in cfg.world.into_iter().enumerate().flat_map(|(ti, row)| {
    let (tmin, tmax) = temp.get(ti).unwrap();
    let veg_i = 2.0 / row.len() as f64;
    row.into_iter().enumerate().map(move |(vi, col)| {
      let v = vi as f64 * veg_i - 1.0;
      (format!("{ti}_{vi}"), (tmin, tmax), (v, v + veg_i), col)
    })
  }) {
    let name = flat_palette.get(&i.to_lowercase()).expect(&format!("idk what {i} is"));
    save(format!("{name}_{t:?}_{v:?}"), json!({
      "type": "lithostitched:replace_partially",
      "dimension": "minecraft:overworld",
      "targets": "#hrt_worldgen:surface_targets",
      "replacement": name.replace("!", ""),
      "parameters": {
        "tectonic:__constants/noise/continents": [
          0.4,
          2.0
        ],
        "temperature": [
          (t.0 * 10000.0).round() / 10000.0,
          (t.1 * 10000.0).round() / 10000.0
        ],
        "humidity": [
          (v.0 * 10000.0).round() / 10000.0,
          (v.1 * 10000.0).round() / 10000.0
        ],
      }
    }));

    let candidates: Vec<&String> = cfg
      .palette
      .iter()
      .filter(|(_, i)| i.values().contains(&name))
      .flat_map(|i| i.1.values())
      .sorted()
      .unique()
      .collect();
    let raw_cell_id = 1.0 / candidates.len() as f64;
    for (n, name) in candidates.iter().enumerate() {
      save(format!("{name}_{t:?}_{v:?}_{n}"), json!({
        "type": "lithostitched:replace_partially",
        "dimension": "minecraft:overworld",
        "priority": 200,
        "targets": "#hrt_worldgen:plateau_targets",
        "replacement": name.replace("!", ""),
        "parameters": {
          "tectonic:__constants/noise/continents": [
            0.4,
            2.0
          ],
          "hrt_worldgen:raw_erosion": [
            0.05,
            0.37
          ],
          "depth": [
            -1.0,
            0.75
          ],
          "hrt_worldgen:raw_cell_id": [
            (n as f64 * raw_cell_id * 10000.0).round() / 10000.0,
            ((n as f64 + 1.) * raw_cell_id * 10000.0).round() / 10000.0
          ],
          "temperature": [
            (t.0 * 10000.0).round() / 10000.0,
            (t.1 * 10000.0).round() / 10000.0
          ],
          "humidity": [
            (v.0 * 10000.0).round() / 10000.0,
            (v.1 * 10000.0).round() / 10000.0
          ],
        }
      }));
    }
  }
}

fn save(name: String, json: serde_json::Value) {
  let data = serde_json::to_string(&json).unwrap();
  fs::write(format!("{ROOT}/{:x}.json", md5::compute(&name)), data).unwrap();
}
